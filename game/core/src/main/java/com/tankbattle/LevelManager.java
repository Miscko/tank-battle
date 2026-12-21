package com.tankbattle;

import com.tankbattle.map.LevelLoader;
import com.tankbattle.map.LoadedLevel;

import java.util.List;

public class LevelManager {
    private static final List<String> LEVEL_PATHS = List.of(
        "maps/level01.txt",
        "maps/level02.txt",
        "maps/level03.txt"
    );

    private final LevelLoader levelLoader;
    private final List<String> levelPaths;
    private final List<LoadedLevel> preloadedLevels;
    private int currentLevelIndex = -1;

    public LevelManager() {
        this(new LevelLoader(), LEVEL_PATHS);
    }

    public LevelManager(LevelLoader levelLoader) {
        this(levelLoader, LEVEL_PATHS);
    }

    public LevelManager(LevelLoader levelLoader, List<String> levelPaths) {
        if (levelPaths.isEmpty()) {
            throw new IllegalArgumentException("At least one level path is required");
        }
        this.levelLoader = levelLoader;
        this.levelPaths = List.copyOf(levelPaths);
        preloadedLevels = null;
    }

    public LevelManager(List<LoadedLevel> preloadedLevels) {
        if (preloadedLevels.isEmpty()) {
            throw new IllegalArgumentException("At least one level is required");
        }
        this.preloadedLevels = List.copyOf(preloadedLevels);
        levelPaths = List.of();
        levelLoader = null;
    }

    public LoadedLevel start() {
        currentLevelIndex = 0;
        return loadCurrent();
    }

    public LoadedLevel advance() {
        if (currentLevelIndex + 1 >= LEVEL_PATHS.size()) {
            return null;
        }
        currentLevelIndex++;
        return loadCurrent();
    }

    public LoadedLevel restart() {
        currentLevelIndex = 0;
        return loadCurrent();
    }

    public int getCurrentLevelNumber() {
        return currentLevelIndex + 1;
    }

    public int getLevelCount() {
        return preloadedLevels == null ? levelPaths.size() : preloadedLevels.size();
    }

    private LoadedLevel loadCurrent() {
        LoadedLevel level = preloadedLevels == null
            ? levelLoader.load(levelPaths.get(currentLevelIndex))
            : preloadedLevels.get(currentLevelIndex);
        return new LoadedLevel(level.map().copy(), level.spawnX(), level.spawnY(), level.enemySpawns());
    }
}
