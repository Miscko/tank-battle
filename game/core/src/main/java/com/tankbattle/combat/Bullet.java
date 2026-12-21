package com.tankbattle.combat;

public class Bullet {
    private final ProjectileOwner owner;
    private final float directionX;
    private final float directionY;
    private final float speed;
    private final float radius;
    private final float damage;

    private float x;
    private float y;
    private boolean active = true;

    public Bullet(
        ProjectileOwner owner,
        float x,
        float y,
        float directionX,
        float directionY,
        float speed,
        float radius,
        float damage
    ) {
        if (owner == null) {
            throw new IllegalArgumentException("Projectile owner cannot be null");
        }
        float directionLength = (float) Math.hypot(directionX, directionY);
        if (directionLength == 0f || speed <= 0f || radius <= 0f || damage <= 0f) {
            throw new IllegalArgumentException("Bullet direction, speed, radius and damage must be positive");
        }

        this.owner = owner;
        this.x = x;
        this.y = y;
        this.directionX = directionX / directionLength;
        this.directionY = directionY / directionLength;
        this.speed = speed;
        this.radius = radius;
        this.damage = damage;
    }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void deactivate() {
        active = false;
    }

    public ProjectileOwner getOwner() {
        return owner;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getDirectionX() {
        return directionX;
    }

    public float getDirectionY() {
        return directionY;
    }

    public float getSpeed() {
        return speed;
    }

    public float getRadius() {
        return radius;
    }

    public float getDamage() {
        return damage;
    }

    public boolean isActive() {
        return active;
    }
}
