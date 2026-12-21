package com.tankbattle;

import com.badlogic.gdx.math.MathUtils;
import com.tankbattle.combat.ProjectileOwner;
import com.tankbattle.combat.ProjectileTeam;
import com.tankbattle.map.CollisionSystem;

import java.util.Collection;

public abstract class Tank implements ProjectileOwner {
    public static final float BOUNDING_RADIUS = (float) Math.hypot(PlayerTank.WIDTH / 2f, PlayerTank.LENGTH / 2f);

    private final int maximumHealth;
    private final float movementSpeed;
    private final float projectileDamage;
    private final float shotCooldown;
    private final ProjectileTeam projectileTeam;
    private float health;
    private float x;
    private float y;
    private float rotationDegrees;

    protected Tank(
        float x,
        float y,
        int maximumHealth,
        float movementSpeed,
        float projectileDamage,
        float shotCooldown,
        ProjectileTeam projectileTeam
    ) {
        if (maximumHealth <= 0 || movementSpeed <= 0f || projectileDamage <= 0f || shotCooldown <= 0f) {
            throw new IllegalArgumentException("Tank health, speed, damage and cooldown must be positive");
        }
        this.x = x;
        this.y = y;
        this.maximumHealth = maximumHealth;
        health = maximumHealth;
        this.movementSpeed = movementSpeed;
        this.projectileDamage = projectileDamage;
        this.shotCooldown = shotCooldown;
        this.projectileTeam = projectileTeam;
    }

    public void move(float directionX, float directionY, float deltaTime, CollisionSystem collisionSystem,
                     Collection<? extends Tank> otherTanks) {
        if (!isAlive()) {
            return;
        }
        float directionLength = (float) Math.hypot(directionX, directionY);
        if (directionLength == 0f) {
            return;
        }
        directionX /= directionLength;
        directionY /= directionLength;
        face(directionX, directionY);
        collisionSystem.move(this, directionX * movementSpeed * deltaTime, directionY * movementSpeed * deltaTime,
            otherTanks);
    }

    public void face(float directionX, float directionY) {
        if (directionX == 0f && directionY == 0f) {
            return;
        }
        rotationDegrees = MathUtils.atan2(directionY, directionX) * MathUtils.radiansToDegrees - 90f;
    }

    public boolean takeDamage(float damage) {
        if (!isAlive() || damage <= 0f) {
            return false;
        }
        health = Math.max(0f, health - damage);
        return health == 0f;
    }

    public void restoreHealth() {
        health = maximumHealth;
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

    public int getMaximumHealth() {
        return maximumHealth;
    }

    public float getHealth() {
        return health;
    }

    public float getMovementSpeed() {
        return movementSpeed;
    }

    public boolean isAlive() {
        return health > 0f;
    }

    @Override
    public ProjectileTeam getProjectileTeam() {
        return projectileTeam;
    }

    @Override
    public float getProjectileDamage() {
        return projectileDamage;
    }

    @Override
    public float getShotCooldown() {
        return shotCooldown;
    }

    @Override
    public float getShotDirectionX() {
        return -MathUtils.sinDeg(rotationDegrees);
    }

    @Override
    public float getShotDirectionY() {
        return MathUtils.cosDeg(rotationDegrees);
    }

    @Override
    public float getMuzzleX() {
        return x + getShotDirectionX() * (PlayerTank.LENGTH / 2f + 3f);
    }

    @Override
    public float getMuzzleY() {
        return y + getShotDirectionY() * (PlayerTank.LENGTH / 2f + 3f);
    }
}
