[CmdletBinding()]
param(
    [switch]$PortableOnly,
    [switch]$SkipLaunchTest
)

$ErrorActionPreference = 'Stop'

$projectRoot = $PSScriptRoot
$distDirectory = Join-Path $projectRoot 'dist'
$jarName = 'TankBattle-0.1.0.jar'
$jarPath = Join-Path $projectRoot (Join-Path 'lwjgl3\build\libs' $jarName)
$inputDirectory = Join-Path $distDirectory 'jpackage-input'
$runtimeImageDirectory = Join-Path $distDirectory '.runtime-image'
$appImageDirectory = Join-Path $distDirectory 'TankBattle'
$portableZip = Join-Path $distDirectory 'TankBattle-0.1.0-Portable.zip'
$installerPath = Join-Path $distDirectory 'TankBattle-0.1.0.exe'
$noticesPath = Join-Path $projectRoot 'THIRD-PARTY-NOTICES.txt'
$mainClass = 'com.tankbattle.lwjgl3.Lwjgl3Launcher'

function Find-WixV3Bin {
    $candle = Get-Command candle.exe -ErrorAction SilentlyContinue
    $light = Get-Command light.exe -ErrorAction SilentlyContinue
    if ($candle -and $light) {
        return (Split-Path -Parent $candle.Source)
    }

    $programFilesX86 = ${env:ProgramFiles(x86)}
    if ($programFilesX86) {
        $installations = Get-ChildItem -Path (Join-Path $programFilesX86 'WiX Toolset v3.*\bin') `
            -Directory -ErrorAction SilentlyContinue | Sort-Object Name -Descending
        foreach ($installation in $installations) {
            if ((Test-Path (Join-Path $installation.FullName 'candle.exe')) -and
                (Test-Path (Join-Path $installation.FullName 'light.exe'))) {
                return $installation.FullName
            }
        }
    }
    return $null
}

if (-not $IsWindows -and $env:OS -ne 'Windows_NT') {
    throw 'This release script only creates Windows x64 packages and must run on Windows.'
}
if (-not [Environment]::Is64BitOperatingSystem) {
    throw 'A 64-bit Windows operating system is required to build the x64 release.'
}

$javaCommand = Get-Command java.exe -ErrorAction SilentlyContinue
$jpackageCommand = Get-Command jpackage.exe -ErrorAction SilentlyContinue
$javacCommand = Get-Command javac.exe -ErrorAction SilentlyContinue
$jlinkCommand = Get-Command jlink.exe -ErrorAction SilentlyContinue
$jarCommand = Get-Command jar.exe -ErrorAction SilentlyContinue
if (-not $javaCommand -or -not $jpackageCommand -or -not $javacCommand -or -not $jlinkCommand -or -not $jarCommand) {
    throw 'JDK 21 (x64) is required. Install a JDK 21 distribution such as Eclipse Temurin, add its bin directory to PATH, then reopen PowerShell.'
}

$jdkBinDirectory = Split-Path -Parent $javaCommand.Source
foreach ($jdkTool in @($javacCommand, $jpackageCommand, $jlinkCommand, $jarCommand)) {
    if ((Split-Path -Parent $jdkTool.Source) -ne $jdkBinDirectory) {
        throw "All Java tools must come from the same JDK 21 installation. Mismatched tool: $($jdkTool.Source)"
    }
}

$previousErrorActionPreference = $ErrorActionPreference
$ErrorActionPreference = 'Continue'
$javaVersion = (& $javaCommand.Source -XshowSettings:properties -version 2>&1 | Out-String)
$ErrorActionPreference = $previousErrorActionPreference
if ($javaVersion -notmatch 'version "21\.') {
    throw "JDK 21 is required. The java.exe found on PATH reports:`n$javaVersion"
}
if ($javaVersion -notmatch 'os\.arch\s*=\s*(amd64|x86_64)') {
    throw "A 64-bit JDK 21 is required. The java.exe found on PATH reports:`n$javaVersion"
}
$jpackageVersion = (& $jpackageCommand.Source --version 2>&1 | Out-String).Trim()
if ($jpackageVersion -notmatch '^21\.') {
    throw "JDK 21 jpackage is required. The jpackage.exe found on PATH reports: $jpackageVersion"
}

New-Item -ItemType Directory -Path $distDirectory -Force | Out-Null

Push-Location $projectRoot
try {
    & (Join-Path $projectRoot 'gradlew.bat') ':core:test' ':lwjgl3:dist' ':lwjgl3:installDist' '--no-daemon' '--console=plain'
    if ($LASTEXITCODE -ne 0) {
        throw "Gradle failed with exit code $LASTEXITCODE."
    }
}
finally {
    Pop-Location
}

if (-not (Test-Path $jarPath)) {
    throw "The Gradle distribution JAR was not created: $jarPath"
}
if (-not (Test-Path $noticesPath)) {
    throw "Dependency license notices are missing: $noticesPath"
}

$jarEntries = @(& jar.exe tf $jarPath)
if ($LASTEXITCODE -ne 0) {
    throw "Could not inspect the distribution JAR: $jarPath"
}
$requiredEntries = @(
    'assets.txt',
    'libgdx.png',
    'maps/level01.txt',
    'maps/level02.txt',
    'maps/level03.txt',
    'com/tankbattle/TankBattleGame.class',
    'com/tankbattle/lwjgl3/Lwjgl3Launcher.class',
    'windows/x64/org/lwjgl/glfw/glfw.dll',
    'windows/x64/org/lwjgl/lwjgl.dll'
)
foreach ($entry in $requiredEntries) {
    if ($jarEntries -notcontains $entry) {
        throw "The distribution JAR is missing a required class, map, asset, or native library: $entry"
    }
}
$assetsDirectory = Join-Path $projectRoot 'assets'
foreach ($assetFile in (Get-ChildItem -LiteralPath $assetsDirectory -File -Recurse)) {
    $relativeAssetPath = $assetFile.FullName.Substring($assetsDirectory.Length + 1).Replace('\', '/')
    if ($jarEntries -notcontains $relativeAssetPath) {
        throw "An asset is missing from the distribution JAR: $relativeAssetPath"
    }
}
foreach ($nativeLibrary in @(
    'gdx64.dll',
    'windows/x64/org/lwjgl/lwjgl.dll',
    'windows/x64/org/lwjgl/glfw/glfw.dll',
    'windows/x64/org/lwjgl/jemalloc/jemalloc.dll',
    'windows/x64/org/lwjgl/openal/OpenAL.dll',
    'windows/x64/org/lwjgl/opengl/lwjgl_opengl.dll',
    'windows/x64/org/lwjgl/stb/lwjgl_stb.dll'
)) {
    if ($jarEntries -notcontains $nativeLibrary) {
        throw "A required Windows native library is missing from the distribution JAR: $nativeLibrary"
    }
}
foreach ($classesDirectory in @(
    (Join-Path $projectRoot 'core\build\classes\java\main'),
    (Join-Path $projectRoot 'lwjgl3\build\classes\java\main')
)) {
    if (-not (Test-Path $classesDirectory)) {
        throw "Compiled Java classes were not found: $classesDirectory"
    }
    foreach ($classFile in (Get-ChildItem -LiteralPath $classesDirectory -Filter '*.class' -File -Recurse)) {
        $relativeClassPath = $classFile.FullName.Substring($classesDirectory.Length + 1).Replace('\', '/')
        if ($jarEntries -notcontains $relativeClassPath) {
            throw "A compiled Java class is missing from the distribution JAR: $relativeClassPath"
        }
    }
}

if (Test-Path $inputDirectory) {
    Remove-Item -LiteralPath $inputDirectory -Recurse -Force
}
New-Item -ItemType Directory -Path $inputDirectory -Force | Out-Null
Copy-Item -LiteralPath $jarPath -Destination (Join-Path $inputDirectory $jarName)
Copy-Item -LiteralPath $noticesPath -Destination (Join-Path $inputDirectory 'THIRD-PARTY-NOTICES.txt')

$runtimeModules = 'java.base,java.datatransfer,java.xml,java.prefs,java.desktop,java.management,jdk.unsupported'
if (Test-Path $runtimeImageDirectory) {
    Remove-Item -LiteralPath $runtimeImageDirectory -Recurse -Force
}
& $jlinkCommand.Source `
    '--add-modules' $runtimeModules `
    '--strip-debug' `
    '--no-header-files' `
    '--no-man-pages' `
    '--compress=zip-6' `
    '--output' $runtimeImageDirectory
if ($LASTEXITCODE -ne 0) {
    throw "jlink failed to create the bundled Java Runtime (exit code $LASTEXITCODE)."
}

if (Test-Path $appImageDirectory) {
    Remove-Item -LiteralPath $appImageDirectory -Recurse -Force
}
if (Test-Path $portableZip) {
    Remove-Item -LiteralPath $portableZip -Force
}
if (Test-Path $installerPath) {
    Remove-Item -LiteralPath $installerPath -Force
}

$jpackageArguments = @(
    '--name', 'TankBattle',
    '--app-version', '0.1.0',
    '--vendor', 'TankBattle',
    '--description', 'TankBattle 0.1.0 Windows x64',
    '--input', $inputDirectory,
    '--main-jar', $jarName,
    '--main-class', $mainClass,
    '--dest', $distDirectory,
    '--runtime-image', $runtimeImageDirectory,
    '--java-options', '--enable-native-access=ALL-UNNAMED',
    '--java-options', '--add-exports=java.base/jdk.internal.misc=ALL-UNNAMED'
)

& $jpackageCommand.Source @jpackageArguments '--type' 'app-image'
if ($LASTEXITCODE -ne 0) {
    throw "jpackage failed to create the Windows application image (exit code $LASTEXITCODE)."
}

$launcherPath = Join-Path $appImageDirectory 'TankBattle.exe'
$packagedJar = Join-Path $appImageDirectory (Join-Path 'app' $jarName)
if (-not (Test-Path $launcherPath) -or -not (Test-Path $packagedJar)) {
    throw "jpackage did not create the expected image or executable under $appImageDirectory"
}
Copy-Item -LiteralPath $noticesPath -Destination (Join-Path $appImageDirectory 'THIRD-PARTY-NOTICES.txt') -Force

$bundledJava = Get-ChildItem -LiteralPath $appImageDirectory -Filter java.exe -File -Recurse |
    Select-Object -First 1
if (-not $bundledJava) {
    throw "The app image does not contain a bundled Java Runtime: $appImageDirectory"
}
$previousErrorActionPreference = $ErrorActionPreference
$ErrorActionPreference = 'Continue'
$bundledJavaVersion = (& $bundledJava.FullName -version 2>&1 | Out-String)
$ErrorActionPreference = $previousErrorActionPreference
if ($bundledJavaVersion -notmatch 'version "21\.') {
    throw "The bundled runtime is not Java 21:`n$bundledJavaVersion"
}

$verifierDirectory = Join-Path $distDirectory 'map-verifier'
if (Test-Path $verifierDirectory) {
    Remove-Item -LiteralPath $verifierDirectory -Recurse -Force
}
New-Item -ItemType Directory -Path $verifierDirectory -Force | Out-Null
$verifierSource = Join-Path $verifierDirectory 'ReleaseMapVerifier.java'
@'
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Files;
import com.tankbattle.map.LevelLoader;

public final class ReleaseMapVerifier {
    public static void main(String[] args) {
        Gdx.files = new Lwjgl3Files();
        LevelLoader loader = new LevelLoader();
        for (String path : new String[] {
            "maps/level01.txt", "maps/level02.txt", "maps/level03.txt"
        }) {
            var level = loader.load(path);
            System.out.printf("%s: %dx%d, %d enemy spawns%n",
                path, level.map().getWidth(), level.map().getHeight(), level.enemySpawns().size());
        }
    }
}
'@ | Set-Content -LiteralPath $verifierSource -Encoding Ascii

& $javacCommand.Source '-encoding' 'UTF-8' '-classpath' $packagedJar '-d' $verifierDirectory $verifierSource
if ($LASTEXITCODE -ne 0) {
    throw 'Could not compile the packaged-map verification helper.'
}
$verifierClasspath = "$packagedJar;$verifierDirectory"
& $bundledJava.FullName '-cp' $verifierClasspath 'ReleaseMapVerifier'
if ($LASTEXITCODE -ne 0) {
    throw 'One or more maps failed to load from the packaged application using its bundled Java Runtime.'
}

if (-not $SkipLaunchTest) {
    $previousPath = $env:PATH
    $launchProcess = $null
    try {
        $env:PATH = Join-Path $env:SystemRoot 'System32'
        $launchProcess = Start-Process -FilePath $launcherPath -WorkingDirectory $env:TEMP -PassThru
        Start-Sleep -Seconds 8
        $launchProcess.Refresh()
        if ($launchProcess.HasExited) {
            throw "TankBattle.exe exited during the independent launch test (exit code $($launchProcess.ExitCode))."
        }
        Write-Host 'PASS: TankBattle.exe remained running from a different working directory with Java removed from PATH.'
    }
    finally {
        $env:PATH = $previousPath
        if ($launchProcess) {
            $launchProcess.Refresh()
            if (-not $launchProcess.HasExited) {
                Stop-Process -Id $launchProcess.Id -Force
            }
        }
    }
}

Compress-Archive -LiteralPath $appImageDirectory -DestinationPath $portableZip -CompressionLevel Optimal

$wixBin = Find-WixV3Bin
if (-not $PortableOnly) {
    if (-not $wixBin) {
        throw @"
The portable image and ZIP are ready, but WiX Toolset v3 (candle.exe and light.exe) is required to build the installer.
Install WiX Toolset 3.14 using:
  winget install --id WiXToolset.WiXToolset --exact
Then reopen PowerShell and rerun:
  .\build-windows.ps1
Installer documentation: https://wixtoolset.org/docs/v3/
"@
    }

    $env:PATH = "$wixBin;$env:PATH"
    $env:WIX = $wixBin
    & $jpackageCommand.Source @jpackageArguments `
        '--type' 'exe' `
        '--win-menu' `
        '--win-menu-group' 'TankBattle' `
        '--win-shortcut' `
        '--win-per-user-install' `
        '--win-upgrade-uuid' '6f8b86c8-1175-4e8d-a330-92d33a2da8c8'
    if ($LASTEXITCODE -ne 0 -or -not (Test-Path $installerPath)) {
        throw "jpackage failed to create the Windows installer at $installerPath (exit code $LASTEXITCODE)."
    }
}

Write-Host ''
Write-Host 'Windows x64 release artifacts:'
foreach ($artifact in @($launcherPath, $portableZip, $installerPath)) {
    if (Test-Path $artifact) {
        $file = Get-Item -LiteralPath $artifact
        Write-Host ('  {0} ({1:N2} MiB)' -f $file.FullName, ($file.Length / 1MB))
    }
}
