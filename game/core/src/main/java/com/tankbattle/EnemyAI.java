package com.tankbattle;

import com.badlogic.gdx.math.Vector2;
import com.tankbattle.map.BattlefieldMap;
import com.tankbattle.map.CollisionSystem;
import com.tankbattle.pathfinding.Pathfinder;

import java.util.Collection;
import java.util.List;

public class EnemyAI {
    public enum State {
        PATROL,
        CHASE,
        ATTACK
    }

    private static final float DETECTION_RANGE = 520f;
    private static final float ATTACK_RANGE = 340f;
    private static final float REPATH_INTERVAL = 0.6f;
    private static final float STUCK_TIMEOUT = 1.2f;
    private static final float WAYPOINT_RADIUS = 9f;
    private static final float[][] PATROL_OFFSETS = {
        {-120f, 0f}, {0f, 120f}, {120f, 0f}, {0f, -120f}
    };

    private State state = State.PATROL;
    private List<Vector2> path = List.of();
    private int waypointIndex;
    private int patrolIndex;
    private float repathTimer;
    private float stuckTimer;
    private float stuckNudgeTimer;
    private float lastX;
    private float lastY;
    private long knownMapRevision = -1;
    private int lastTargetColumn = -1;
    private int lastTargetRow = -1;

    public boolean update(
        EnemyTank enemy,
        PlayerTank player,
        CollisionSystem collisionSystem,
        BattlefieldMap map,
        Collection<? extends Tank> otherTanks,
        float deltaTime
    ) {
        if (!enemy.isAlive()) {
            return false;
        }

        float offsetX = player.getX() - enemy.getX();
        float offsetY = player.getY() - enemy.getY();
        float distance = (float) Math.hypot(offsetX, offsetY);
        boolean hasLineOfSight = player.isAlive()
            && collisionSystem.hasLineOfSight(enemy.getX(), enemy.getY(), player.getX(), player.getY());

        if (player.isAlive() && distance <= ATTACK_RANGE && hasLineOfSight) {
            state = State.ATTACK;
            enemy.face(offsetX, offsetY);
            stuckTimer = 0f;
            return true;
        }

        if (player.isAlive() && distance <= DETECTION_RANGE) {
            state = State.CHASE;
            followTarget(enemy, player.getX(), player.getY(), collisionSystem, map, otherTanks, deltaTime);
            return false;
        }

        state = State.PATROL;
        float[] offset = PATROL_OFFSETS[patrolIndex];
        float targetX = enemy.getSpawnX() + offset[0];
        float targetY = enemy.getSpawnY() + offset[1];
        if (Math.hypot(targetX - enemy.getX(), targetY - enemy.getY()) < WAYPOINT_RADIUS) {
            patrolIndex = (patrolIndex + 1) % PATROL_OFFSETS.length;
            offset = PATROL_OFFSETS[patrolIndex];
            targetX = enemy.getSpawnX() + offset[0];
            targetY = enemy.getSpawnY() + offset[1];
            repathTimer = 0f;
        }
        followTarget(enemy, targetX, targetY, collisionSystem, map, otherTanks, deltaTime);
        return false;
    }

    private void followTarget(
        EnemyTank enemy,
        float targetX,
        float targetY,
        CollisionSystem collisionSystem,
        BattlefieldMap map,
        Collection<? extends Tank> otherTanks,
        float deltaTime
    ) {
        repathTimer -= deltaTime;
        int targetColumn = Math.max(0, Math.min(map.getWidth() - 1,
            (int) (targetX / BattlefieldMap.TILE_SIZE)));
        int targetRow = Math.max(0, Math.min(map.getHeight() - 1,
            map.getHeight() - 1 - (int) (targetY / BattlefieldMap.TILE_SIZE)));
        boolean targetChanged = targetColumn != lastTargetColumn || targetRow != lastTargetRow;
        boolean mapChanged = knownMapRevision != map.getRevision();

        if (repathTimer <= 0f || targetChanged || mapChanged) {
            path = Pathfinder.findPath(map, collisionSystem, enemy.getX(), enemy.getY(), targetX, targetY);
            waypointIndex = path.size() > 1 ? 1 : 0;
            repathTimer = REPATH_INTERVAL;
            knownMapRevision = map.getRevision();
            lastTargetColumn = targetColumn;
            lastTargetRow = targetRow;
        }

        if (stuckNudgeTimer > 0f) {
            stuckNudgeTimer -= deltaTime;
            enemy.move(-enemy.getShotDirectionY(), enemy.getShotDirectionX(), deltaTime, collisionSystem, otherTanks);
            return;
        }

        if (!path.isEmpty()) {
            while (waypointIndex < path.size() - 1
                && Math.hypot(
                    enemy.getX() - path.get(waypointIndex).x,
                    enemy.getY() - path.get(waypointIndex).y
                ) < WAYPOINT_RADIUS) {
                waypointIndex++;
            }
            Vector2 waypoint = path.get(Math.min(waypointIndex, path.size() - 1));
            float directionX = waypoint.x - enemy.getX();
            float directionY = waypoint.y - enemy.getY();
            if (Math.hypot(directionX, directionY) > WAYPOINT_RADIUS) {
                enemy.move(directionX, directionY, deltaTime, collisionSystem, otherTanks);
            }
        }

        float moved = (float) Math.hypot(enemy.getX() - lastX, enemy.getY() - lastY);
        if (moved < 0.25f) {
            stuckTimer += deltaTime;
        } else {
            stuckTimer = 0f;
        }
        lastX = enemy.getX();
        lastY = enemy.getY();
        if (stuckTimer >= STUCK_TIMEOUT) {
            stuckTimer = 0f;
            repathTimer = 0f;
            stuckNudgeTimer = 0.35f;
            patrolIndex = (patrolIndex + 1) % PATROL_OFFSETS.length;
        }
    }

    public State getState() {
        return state;
    }
}
