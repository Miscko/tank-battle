package com.tankbattle.map;

public class BattlefieldMap {
    public static final float TILE_SIZE = 40f;

    private final int width;
    private final int height;
    private final TileType[][] tiles;
    private long revision;

    public BattlefieldMap(TileType[][] tiles) {
        if (tiles.length == 0 || tiles[0].length == 0) {
            throw new IllegalArgumentException("Розмір карти має бути більшим за нуль");
        }

        height = tiles.length;
        width = tiles[0].length;
        this.tiles = new TileType[height][width];
        for (int row = 0; row < height; row++) {
            if (tiles[row].length != width) {
                throw new IllegalArgumentException("Усі рядки карти мають бути однакової довжини");
            }
            this.tiles[row] = tiles[row].clone();
        }
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public float getPixelWidth() {
        return width * TILE_SIZE;
    }

    public float getPixelHeight() {
        return height * TILE_SIZE;
    }

    public TileType getTile(int column, int row) {
        if (!isInBounds(column, row)) {
            throw new IndexOutOfBoundsException("Координати тайла поза картою: " + column + ", " + row);
        }
        return tiles[row][column];
    }

    public void setTile(int column, int row, TileType tile) {
        if (!isInBounds(column, row)) {
            throw new IndexOutOfBoundsException("Координати тайла поза картою: " + column + ", " + row);
        }
        if (tile == null) {
            throw new IllegalArgumentException("Тип тайла не може бути null");
        }
        if (tiles[row][column] != tile) {
            tiles[row][column] = tile;
            revision++;
        }
    }

    public long getRevision() {
        return revision;
    }

    public BattlefieldMap copy() {
        return new BattlefieldMap(tiles);
    }

    public boolean isInBounds(int column, int row) {
        return column >= 0 && column < width && row >= 0 && row < height;
    }

    public TileType getTileAtWorldCell(int column, int worldRow) {
        return getTile(column, height - worldRow - 1);
    }
}
