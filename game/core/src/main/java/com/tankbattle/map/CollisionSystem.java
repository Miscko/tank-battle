package com.tankbattle.map;

import com.tankbattle.combat.Bullet;
import com.tankbattle.combat.ProjectileImpact;
import com.tankbattle.Tank;

import java.util.Collection;

public class CollisionSystem {
    private static final float MAX_STEP_SIZE = 4f;
    private static final float MAX_PROJECTILE_STEP_SIZE = 2f;

    private final BattlefieldMap map;

    public CollisionSystem(BattlefieldMap map) {
        this.map = map;
    }

    public void move(Tank tank, float deltaX, float deltaY, Collection<? extends Tank> otherTanks) {
        resolveAxis(tank, deltaX, true, otherTanks);
        resolveAxis(tank, deltaY, false, otherTanks);
    }

    public void move(Tank tank, float deltaX, float deltaY) {
        move(tank, deltaX, deltaY, java.util.List.of());
    }

    private void resolveAxis(Tank tank, float displacement, boolean horizontal, Collection<? extends Tank> otherTanks) {
        int steps = Math.max(1, (int) Math.ceil(Math.abs(displacement) / MAX_STEP_SIZE));
        float step = displacement / steps;

        for (int i = 0; i < steps; i++) {
            float startX = tank.getX();
            float startY = tank.getY();
            float candidateX = horizontal ? startX + step : startX;
            float candidateY = horizontal ? startY : startY + step;
            if (canOccupyTank(tank, candidateX, candidateY, otherTanks)) {
                tank.setPosition(candidateX, candidateY);
                continue;
            }

            float low = 0f;
            float high = 1f;
            for (int iteration = 0; iteration < 12; iteration++) {
                float fraction = (low + high) / 2f;
                candidateX = horizontal ? startX + step * fraction : startX;
                candidateY = horizontal ? startY : startY + step * fraction;
                if (canOccupyTank(tank, candidateX, candidateY, otherTanks)) {
                    low = fraction;
                } else {
                    high = fraction;
                }
            }

            candidateX = horizontal ? startX + step * low : startX;
            candidateY = horizontal ? startY : startY + step * low;
            tank.setPosition(candidateX, candidateY);
            return;
        }
    }

    public boolean canOccupy(float centerX, float centerY, float radius) {
        if (centerX - radius < 0f || centerY - radius < 0f
            || centerX + radius > map.getPixelWidth() || centerY + radius > map.getPixelHeight()) {
            return false;
        }

        int minColumn = (int) Math.floor((centerX - radius) / BattlefieldMap.TILE_SIZE);
        int maxColumn = (int) Math.floor((centerX + radius) / BattlefieldMap.TILE_SIZE);
        int minRow = (int) Math.floor((centerY - radius) / BattlefieldMap.TILE_SIZE);
        int maxRow = (int) Math.floor((centerY + radius) / BattlefieldMap.TILE_SIZE);
        for (int row = minRow; row <= maxRow; row++) {
            for (int column = minColumn; column <= maxColumn; column++) {
                if (!map.isInBounds(column, map.getHeight() - row - 1)) {
                    return false;
                }
                TileType tile = map.getTileAtWorldCell(column, row);
                if (blocksTank(tile) && overlapsTile(centerX, centerY, radius, column, row)) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean canOccupyTank(Tank tank, float centerX, float centerY, Collection<? extends Tank> otherTanks) {
        if (!canOccupy(centerX, centerY, Tank.BOUNDING_RADIUS)) {
            return false;
        }
        float minimumDistanceSquared = (Tank.BOUNDING_RADIUS * 2f) * (Tank.BOUNDING_RADIUS * 2f);
        for (Tank other : otherTanks) {
            if (other == tank || !other.isAlive()) {
                continue;
            }
            float offsetX = centerX - other.getX();
            float offsetY = centerY - other.getY();
            if (offsetX * offsetX + offsetY * offsetY < minimumDistanceSquared) {
                return false;
            }
        }
        return true;
    }

    public ProjectileImpact moveProjectile(Bullet bullet, float deltaTime, Collection<? extends Tank> tanks) {
        float distance = bullet.getSpeed() * deltaTime;
        int steps = Math.max(1, (int) Math.ceil(distance / MAX_PROJECTILE_STEP_SIZE));
        float stepX = bullet.getDirectionX() * distance / steps;
        float stepY = bullet.getDirectionY() * distance / steps;

        for (int step = 0; step < steps; step++) {
            float nextX = bullet.getX() + stepX;
            float nextY = bullet.getY() + stepY;
            if (nextX < 0f || nextY < 0f || nextX > map.getPixelWidth() || nextY > map.getPixelHeight()) {
                bullet.deactivate();
                return null;
            }

            ProjectileImpact impact = findProjectileImpact(nextX, nextY, bullet.getRadius());
            if (impact != null) {
                bullet.setPosition(impact.x(), impact.y());
                bullet.deactivate();
                if (impact.tileType() == TileType.BRICK) {
                    map.setTile(impact.column(), impact.row(), TileType.EMPTY);
                }
                return impact;
            }
            Tank hitTank = findTankImpact(bullet, nextX, nextY, tanks);
            if (hitTank != null) {
                bullet.setPosition(nextX, nextY);
                bullet.deactivate();
                return new ProjectileImpact(nextX, nextY, -1, -1, null, hitTank);
            }
            bullet.setPosition(nextX, nextY);
        }
        return null;
    }

    public ProjectileImpact moveProjectile(Bullet bullet, float deltaTime) {
        return moveProjectile(bullet, deltaTime, java.util.List.of());
    }

    private Tank findTankImpact(Bullet bullet, float projectileX, float projectileY,
                                Collection<? extends Tank> tanks) {
        float combinedRadius = bullet.getRadius() + Tank.BOUNDING_RADIUS;
        float minimumDistanceSquared = combinedRadius * combinedRadius;
        for (Tank tank : tanks) {
            if (!tank.isAlive() || tank == bullet.getOwner()
                || tank.getProjectileTeam() == bullet.getOwner().getProjectileTeam()) {
                continue;
            }
            float offsetX = projectileX - tank.getX();
            float offsetY = projectileY - tank.getY();
            if (offsetX * offsetX + offsetY * offsetY < minimumDistanceSquared) {
                return tank;
            }
        }
        return null;
    }

    public boolean hasLineOfSight(float startX, float startY, float endX, float endY) {
        float distance = (float) Math.hypot(endX - startX, endY - startY);
        int steps = Math.max(1, (int) Math.ceil(distance / (BattlefieldMap.TILE_SIZE / 4f)));
        for (int step = 1; step < steps; step++) {
            float fraction = (float) step / steps;
            float x = startX + (endX - startX) * fraction;
            float y = startY + (endY - startY) * fraction;
            int column = (int) Math.floor(x / BattlefieldMap.TILE_SIZE);
            int worldRow = (int) Math.floor(y / BattlefieldMap.TILE_SIZE);
            if (!map.isInBounds(column, map.getHeight() - worldRow - 1)) {
                return false;
            }
            TileType tile = map.getTileAtWorldCell(column, worldRow);
            if (tile == TileType.BRICK || tile == TileType.STEEL) {
                return false;
            }
        }
        return true;
    }

    private ProjectileImpact findProjectileImpact(float centerX, float centerY, float radius) {
        int minColumn = Math.max(0, (int) Math.floor((centerX - radius) / BattlefieldMap.TILE_SIZE));
        int maxColumn = Math.min(map.getWidth() - 1, (int) Math.floor((centerX + radius) / BattlefieldMap.TILE_SIZE));
        int minRow = Math.max(0, (int) Math.floor((centerY - radius) / BattlefieldMap.TILE_SIZE));
        int maxRow = Math.min(map.getHeight() - 1, (int) Math.floor((centerY + radius) / BattlefieldMap.TILE_SIZE));

        for (int worldRow = minRow; worldRow <= maxRow; worldRow++) {
            for (int column = minColumn; column <= maxColumn; column++) {
                TileType tile = map.getTileAtWorldCell(column, worldRow);
                if (tile != TileType.BRICK && tile != TileType.STEEL) {
                    continue;
                }
                if (overlapsTile(centerX, centerY, radius, column, worldRow)) {
                    return new ProjectileImpact(
                        centerX, centerY, column, map.getHeight() - worldRow - 1, tile, null
                    );
                }
            }
        }
        return null;
    }

    private boolean overlapsTile(float centerX, float centerY, float radius, int column, int worldRow) {
        float tileLeft = column * BattlefieldMap.TILE_SIZE;
        float tileBottom = worldRow * BattlefieldMap.TILE_SIZE;
        float closestX = Math.max(tileLeft, Math.min(centerX, tileLeft + BattlefieldMap.TILE_SIZE));
        float closestY = Math.max(tileBottom, Math.min(centerY, tileBottom + BattlefieldMap.TILE_SIZE));
        float offsetX = centerX - closestX;
        float offsetY = centerY - closestY;
        return offsetX * offsetX + offsetY * offsetY < radius * radius;
    }

    private boolean blocksTank(TileType tile) {
        return tile != TileType.EMPTY;
    }

}
