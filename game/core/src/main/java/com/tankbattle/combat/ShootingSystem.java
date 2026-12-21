package com.tankbattle.combat;

import com.tankbattle.map.CollisionSystem;
import com.tankbattle.Tank;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Collection;
import java.util.function.Consumer;

public class ShootingSystem {
    public static final float SHOT_COOLDOWN = 0.4f;
    public static final float BULLET_SPEED = 500f;
    public static final float BULLET_RADIUS = 4f;
    public static final float BULLET_DAMAGE = 1f;

    private final List<Bullet> bullets = new ArrayList<>();
    private final List<ImpactEffect> impactEffects = new ArrayList<>();
    private final Map<ProjectileOwner, Float> cooldowns = new IdentityHashMap<>();

    public void update(float deltaTime, ProjectileOwner owner, boolean fireRequested, CollisionSystem collisionSystem) {
        Collection<ProjectileOwner> firingOwners = fireRequested ? List.of(owner) : List.of();
        update(deltaTime, collisionSystem, List.of(), firingOwners, ignored -> { });
    }

    public void update(float deltaTime, CollisionSystem collisionSystem, Collection<? extends Tank> tanks,
                       Collection<? extends ProjectileOwner> firingOwners, Consumer<Tank> destructionHandler) {
        updateBullets(deltaTime, collisionSystem, tanks, destructionHandler);
        updateImpactEffects(deltaTime);

        cooldowns.replaceAll((owner, remaining) -> Math.max(0f, remaining - deltaTime));
        cooldowns.keySet().removeIf(owner -> !owner.isAlive());
        for (ProjectileOwner owner : firingOwners) {
            if (!owner.isAlive() || cooldowns.getOrDefault(owner, 0f) > 0f) {
                continue;
            }
            bullets.add(new Bullet(
                owner, owner.getMuzzleX(), owner.getMuzzleY(), owner.getShotDirectionX(), owner.getShotDirectionY(),
                BULLET_SPEED, BULLET_RADIUS, owner.getProjectileDamage()
            ));
            cooldowns.put(owner, owner.getShotCooldown());
        }
    }

    private void updateBullets(float deltaTime, CollisionSystem collisionSystem, Collection<? extends Tank> tanks,
                               Consumer<Tank> destructionHandler) {
        Iterator<Bullet> bulletIterator = bullets.iterator();
        while (bulletIterator.hasNext()) {
            Bullet bullet = bulletIterator.next();
            ProjectileImpact impact = collisionSystem.moveProjectile(bullet, deltaTime, tanks);
            if (impact != null) {
                impactEffects.add(new ImpactEffect(impact.x(), impact.y()));
                if (impact.hitTank() != null && impact.hitTank().takeDamage(bullet.getDamage())) {
                    destructionHandler.accept(impact.hitTank());
                }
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

    public void clear() {
        bullets.clear();
        impactEffects.clear();
        cooldowns.clear();
    }
}
