package com.tankbattle.map;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.tankbattle.PlayerTank;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class LevelLoader {
    private static final char PLAYER_SPAWN_SYMBOL = 'P';

    public LoadedLevel load(String assetPath) {
        FileHandle file = Gdx.files.internal(assetPath);
        if (!file.exists()) {
            throw new IllegalArgumentException("Could not load level '" + assetPath + "': file not found");
        }

        String content;
        try {
            content = file.readString(StandardCharsets.UTF_8.name());
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException("Could not read level file '" + assetPath + "'", exception);
        }

        String[] sourceRows = content.split("\\R", -1);
        int rowCount = sourceRows.length;
        if (rowCount > 0 && sourceRows[rowCount - 1].isEmpty()) {
            rowCount--;
        }
        if (rowCount == 0) {
            throw invalidMap(assetPath, "file is empty");
        }

        List<String> rows = new ArrayList<>(rowCount);
        for (int row = 0; row < rowCount; row++) {
            String line = sourceRows[row];
            if (row == 0 && line.startsWith("\uFEFF")) {
                line = line.substring(1);
            }
            if (line.isEmpty()) {
                throw invalidMap(assetPath, "row " + (row + 1) + " is empty");
            }
            if (row > 0 && line.length() != rows.get(0).length()) {
                throw invalidMap(
                    assetPath,
                    "row " + (row + 1) + " has width " + line.length()
                        + ", expected " + rows.get(0).length()
                );
            }
            rows.add(line);
        }

        TileType[][] tiles = new TileType[rowCount][rows.get(0).length()];
        int spawnCount = 0;
        float spawnX = 0f;
        float spawnY = 0f;
        for (int row = 0; row < rowCount; row++) {
            String line = rows.get(row);
            for (int column = 0; column < line.length(); column++) {
                char symbol = line.charAt(column);
                if (symbol == PLAYER_SPAWN_SYMBOL) {
                    spawnCount++;
                    tiles[row][column] = TileType.EMPTY;
                    spawnX = (column + 0.5f) * BattlefieldMap.TILE_SIZE;
                    spawnY = (rowCount - row - 0.5f) * BattlefieldMap.TILE_SIZE;
                } else {
                    try {
                        tiles[row][column] = TileType.fromSymbol(symbol);
                    } catch (IllegalArgumentException exception) {
                        throw invalidMap(
                            assetPath,
                            "unknown tile symbol '" + symbol + "' at row " + (row + 1)
                                + ", column " + (column + 1)
                        );
                    }
                }
            }
        }

        if (spawnCount != 1) {
            throw invalidMap(assetPath, "expected exactly one player spawn marker P, found " + spawnCount);
        }

        BattlefieldMap map = new BattlefieldMap(tiles);
        CollisionSystem collisionSystem = new CollisionSystem(map);
        if (!collisionSystem.canOccupy(spawnX, spawnY, PlayerTank.BOUNDING_RADIUS)) {
            throw invalidMap(
                assetPath,
                "player spawn marker P does not have enough clearance for the tank collision radius"
            );
        }
        return new LoadedLevel(map, spawnX, spawnY);
    }

    private IllegalArgumentException invalidMap(String assetPath, String reason) {
        return new IllegalArgumentException("Invalid level file '" + assetPath + "': " + reason);
    }
}
