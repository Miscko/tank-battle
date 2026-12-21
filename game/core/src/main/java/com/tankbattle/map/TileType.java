package com.tankbattle.map;

public enum TileType {
    EMPTY('.'),
    BRICK('#'),
    STEEL('S'),
    WATER('~');

    private final char symbol;

    TileType(char symbol) {
        this.symbol = symbol;
    }

    public char getSymbol() {
        return symbol;
    }

    public static TileType fromSymbol(char symbol) {
        return switch (symbol) {
            case '.' -> EMPTY;
            case '#' -> BRICK;
            case 'S' -> STEEL;
            case '~' -> WATER;
            default -> throw new IllegalArgumentException("Невідомий символ тайла: '" + symbol + "'");
        };
    }
}
