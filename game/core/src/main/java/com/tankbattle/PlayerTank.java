package com.tankbattle;

import com.badlogic.gdx.math.MathUtils;
import com.tankbattle.combat.ProjectileOwner;
import com.tankbattle.map.CollisionSystem;

public class PlayerTank implements ProjectileOwner {
    public static final float WIDTH = 42f;
    public static final float LENGTH = 56f;
    public static final float BOUNDING_RADIUS = (float) Math.hypot(WIDTH / 2f, LENGTH / 2f);
    private static final float MOVEMENT_SPEED = 220f;

    private float x;
    private float y;
    private float rotationDegrees;

    public PlayerTank(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void move(float directionX, float directionY, float deltaTime, CollisionSystem collisionSystem) {
        float directionLength = (float) Math.hypot(directionX, directionY);
        if (directionLength == 0f) {
            return;
        }

        directionX /= directionLength;
        directionY /= directionLength;
        rotationDegrees = MathUtils.atan2(directionY, directionX) * MathUtils.radiansToDegrees - 90f;

        collisionSystem.move(this, directionX * MOVEMENT_SPEED * deltaTime, directionY * MOVEMENT_SPEED * deltaTime);
    }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getRotationDegrees() {
        return rotationDegrees;
    }

    @Override
    public float getMuzzleX() {
        return x + getShotDirectionX() * (LENGTH / 2f + 3f);
    }

    @Override
    public float getMuzzleY() {
        return y + getShotDirectionY() * (LENGTH / 2f + 3f);
    }

    @Override
    public float getShotDirectionX() {
        return -MathUtils.sinDeg(rotationDegrees);
    }

    @Override
    public float getShotDirectionY() {
        return MathUtils.cosDeg(rotationDegrees);
    }
}
