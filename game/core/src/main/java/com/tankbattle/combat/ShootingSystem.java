package com.tankbattle.combat;

import com.tankbattle.map.CollisionSystem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class ShootingSystem {
    public static final float SHOT_COOLDOWN = 0.4f;
    public static final float BULLET_SPEED = 500f;
    public static final float BULLET_RADIUS = 4f;
    public static final float BULLET_DAMAGE = 1f;

    private final List<Bullet> bullets = new ArrayList<>();
    private final List<ImpactEffect> impactEffects = new ArrayList<>();
    private final Map<ProjectileOwner, Float> cooldowns = new IdentityHashMap<>();

    public void update(float deltaTime, ProjectileOwner owner, boolean fireRequested, CollisionSystem collisionSystem) {
        updateBullets(deltaTime, collisionSystem);
        updateImpactEffects(deltaTime);

        float cooldownRemaining = Math.max(0f, cooldowns.getOrDefault(owner, 0f) - deltaTime);
        if (fireRequested && cooldownRemaining == 0f) {
            bullets.add(new Bullet(
                owner,
                owner.getMuzzleX(),
                owner.getMuzzleY(),
                owner.getShotDirectionX(),
                owner.getShotDirectionY(),
                BULLET_SPEED,
                BULLET_RADIUS,
                BULLET_DAMAGE
            ));
            cooldownRemaining = SHOT_COOLDOWN;
        }
        if (cooldownRemaining == 0f) {
            cooldowns.remove(owner);
        } else {
            cooldowns.put(owner, cooldownRemaining);
        }
    }

    private void updateBullets(float deltaTime, CollisionSystem collisionSystem) {
        Iterator<Bullet> bulletIterator = bullets.iterator();
        while (bulletIterator.hasNext()) {
            Bullet bullet = bulletIterator.next();
            ProjectileImpact impact = collisionSystem.moveProjectile(bullet, deltaTime);
            if (impact != null) {
                impactEffects.add(new ImpactEffect(impact.x(), impact.y()));
            }
            if (!bullet.isActive()) {
                bulletIterator.remove();
            }
        }
    }

    private void updateImpactEffects(float deltaTime) {
        Iterator<ImpactEffect> effectIterator = impactEffects.iterator();
        while (effectIterator.hasNext()) {
            ImpactEffect effect = effectIterator.next();
            effect.update(deltaTime);
            if (!effect.isActive()) {
                effectIterator.remove();
            }
        }
    }

    public List<Bullet> getBullets() {
        return Collections.unmodifiableList(bullets);
    }

    public List<ImpactEffect> getImpactEffects() {
        return Collections.unmodifiableList(impactEffects);
    }
}
