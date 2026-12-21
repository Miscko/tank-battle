package com.tankbattle.combat;

import com.tankbattle.map.TileType;

public record ProjectileImpact(float x, float y, int column, int row, TileType tileType) {
}
