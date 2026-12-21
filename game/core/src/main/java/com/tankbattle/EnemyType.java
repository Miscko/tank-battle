package com.tankbattle;

public enum EnemyType {
    SCOUT(50, 150f, 10f, 100, 1.2f),
    STANDARD(100, 110f, 15f, 200, 1.5f),
    HEAVY(200, 65f, 25f, 400, 1.8f);

    private final int maximumHealth;
    private final float movementSpeed;
    private final float damage;
    private final int scoreReward;
    private final float shootingCooldown;

    EnemyType(int maximumHealth, float movementSpeed, float damage, int scoreReward, float shootingCooldown) {
        this.maximumHealth = maximumHealth;
        this.movementSpeed = movementSpeed;
        this.damage = damage;
        this.scoreReward = scoreReward;
        this.shootingCooldown = shootingCooldown;
    }

    public int getMaximumHealth() {
        return maximumHealth;
    }

    public float getMovementSpeed() {
        return movementSpeed;
    }

    public float getDamage() {
        return damage;
    }

    public int getScoreReward() {
        return scoreReward;
    }

    public float getShootingCooldown() {
        return shootingCooldown;
    }
}
