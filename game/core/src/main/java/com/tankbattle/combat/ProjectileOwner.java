package com.tankbattle.combat;

public interface ProjectileOwner {
    default ProjectileTeam getProjectileTeam() {
        return ProjectileTeam.PLAYER;
    }

    float getMuzzleX();

    float getMuzzleY();

    float getShotDirectionX();

    float getShotDirectionY();

    default float getProjectileDamage() {
        return ShootingSystem.BULLET_DAMAGE;
    }

    default float getShotCooldown() {
        return ShootingSystem.SHOT_COOLDOWN;
    }

    default boolean isAlive() {
        return true;
    }
}
