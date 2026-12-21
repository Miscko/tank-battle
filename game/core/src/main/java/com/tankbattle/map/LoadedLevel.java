package com.tankbattle.map;

import java.util.List;

public record LoadedLevel(BattlefieldMap map, float spawnX, float spawnY, List<EnemySpawn> enemySpawns) {
    public LoadedLevel {
        enemySpawns = List.copyOf(enemySpawns);
    }

    public LoadedLevel(BattlefieldMap map, float spawnX, float spawnY) {
        this(map, spawnX, spawnY, List.of());
    }
}
