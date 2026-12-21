package com.tankbattle;

import com.tankbattle.combat.ProjectileTeam;

public class EnemyTank extends Tank {
    private final EnemyType type;
    private final float spawnX;
    private final float spawnY;
    private final EnemyAI ai;

    public EnemyTank(EnemyType type, float x, float y) {
        super(x, y, type.getMaximumHealth(), type.getMovementSpeed(), type.getDamage(),
            type.getShootingCooldown(), ProjectileTeam.ENEMY);
        this.type = type;
        spawnX = x;
        spawnY = y;
        ai = new EnemyAI();
    }

    public EnemyType getType() {
        return type;
    }

    public int getScoreReward() {
        return type.getScoreReward();
    }

    public float getSpawnX() {
        return spawnX;
    }

    public float getSpawnY() {
        return spawnY;
    }

    public EnemyAI getAi() {
        return ai;
    }
}
