package com.tankbattle.combat;

import com.tankbattle.map.TileType;
import com.tankbattle.Tank;

public record ProjectileImpact(float x, float y, int column, int row, TileType tileType, Tank hitTank) {
}
