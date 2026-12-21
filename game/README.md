# TankBattle

A [libGDX](https://libgdx.com/) project generated with [gdx-liftoff](https://github.com/libgdx/gdx-liftoff).

This project was generated with a template including simple application launchers and an `ApplicationAdapter` extension that draws libGDX logo.

## Platforms

- `core`: Main module with the application logic shared by all platforms.
- `lwjgl3`: Primary desktop platform using LWJGL3; was called 'desktop' in older docs.

## Gradle

This project uses [Gradle](https://gradle.org/) to manage dependencies.
The Gradle wrapper was included, so you can run Gradle tasks using `gradlew.bat` or `./gradlew` commands.
Useful Gradle tasks and flags:

- `--continue`: when using this flag, errors will not stop the tasks from running.
- `--daemon`: thanks to this flag, Gradle daemon will be used to run chosen tasks.
- `--offline`: when using this flag, cached dependency archives will be used.
- `--refresh-dependencies`: this flag forces validation of all dependencies. Useful for snapshot versions.
- `build`: builds sources and archives of every project.
- `cleanEclipse`: removes Eclipse project data.
- `cleanIdea`: removes IntelliJ project data.
- `clean`: removes `build` folders, which store compiled classes and built archives.
- `eclipse`: generates Eclipse project data.
- `idea`: generates IntelliJ project data.
- `lwjgl3:jar`: builds application's runnable jar, which can be found at `lwjgl3/build/libs`.
- `lwjgl3:run`: starts the application.
- `test`: runs unit tests (if any).

Note that most tasks that are not specific to a single project can be run with `name:` prefix, where the `name` should be replaced with the ID of a specific project.
For example, `core:clean` removes `build` folder only from the `core` project.

## Battlefield maps

Text maps are stored in `assets/maps` and use one character per tile. The tank's
collision radius is 35 world units and each tile is 40 world units wide. Keep
every intended corridor at least three tiles (120 world units) wide so the tank
can pass with clearance; leave a valid, unobstructed spawn marker `P` in each
level. Use `#` for brick, `S` for steel, `~` for water and `.` for open ground.
Use `1`, `2` and `3` for SCOUT, STANDARD and HEAVY enemy spawns. All spawn points
must have tank-radius clearance and may not overlap.

## Controls

- WASD or arrow keys: move the player tank.
- SPACE: fire (hold to fire repeatedly).
- ESC: pause or resume.
- R: restart after game over or victory.

## Windows alpha release (0.1.0)

`build-windows.ps1` builds the Windows x64 release into the ignored `dist`
directory. It runs the core tests and `:lwjgl3:dist`, creates an application
image with a bundled Java 21 runtime created by `jlink`, checks all compiled
classes, packaged maps and native libraries, loads all three maps through the
packaged JAR/runtime, and tests the executable from a different working
directory with Java removed from `PATH`.

### Build requirements

- Windows x64.
- A JDK 21 x64 installation with `java`, `javac`, and `jpackage` on `PATH`.
- WiX Toolset 3 with `candle.exe` and `light.exe` on `PATH` to build the EXE
  installer. Install it with
  `winget install --id WiXToolset.WiXToolset --exact`, then reopen PowerShell.

From the `game` directory, run:

```powershell
.\build-windows.ps1
```

If the current PowerShell execution policy blocks local scripts, run
`powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\build-windows.ps1`.
This applies only to that PowerShell process and does not change the system
execution policy.

The script reports missing JDK/WiX tools explicitly. If WiX is unavailable, the
portable image and ZIP are still built, and the script prints the install
instructions before returning an error. To intentionally build only the
portable release, use `.\build-windows.ps1 -PortableOnly`. Use
`-SkipLaunchTest` only in a non-interactive/headless Windows session; it skips
the graphical launch check but still verifies the bundled runtime and map
loading.

The generated files are:

- `dist\TankBattle\TankBattle.exe` — self-contained application image and
  bundled runtime.
- `dist\TankBattle-0.1.0.exe` — WiX-backed installer, with desktop and Start
  Menu shortcuts, per-user installation, and Windows uninstall registration.
- `dist\TankBattle-0.1.0-Portable.zip` — zipped complete application image.

The application image and installer contain `THIRD-PARTY-NOTICES.txt`; the
bundled Java runtime includes its own legal notices. See
`RELEASE-NOTES-0.1.0.md` for the alpha feature list, controls, and limitations.
