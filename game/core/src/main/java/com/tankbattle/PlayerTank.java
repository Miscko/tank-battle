package com.tankbattle;

import com.tankbattle.combat.ProjectileTeam;
import com.tankbattle.map.CollisionSystem;

import java.util.List;

public class PlayerTank extends Tank {
    public static final float WIDTH = 42f;
    public static final float LENGTH = 56f;
    public static final float BOUNDING_RADIUS = Tank.BOUNDING_RADIUS;
    public static final int MAXIMUM_HEALTH = 100;
    public static final float MOVEMENT_SPEED = 220f;
    public static final float PROJECTILE_DAMAGE = 25f;

    public PlayerTank(float x, float y) {
        super(x, y, MAXIMUM_HEALTH, MOVEMENT_SPEED, PROJECTILE_DAMAGE, 0.4f, ProjectileTeam.PLAYER);
    }

    public void move(float directionX, float directionY, float deltaTime, CollisionSystem collisionSystem) {
        move(directionX, directionY, deltaTime, collisionSystem, List.of());
    }
}
