package com.tankbattle.pathfinding;

import com.badlogic.gdx.math.Vector2;
import com.tankbattle.map.BattlefieldMap;
import com.tankbattle.map.CollisionSystem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public final class Pathfinder {
    private static final float NAVIGATION_CELL_SIZE = BattlefieldMap.TILE_SIZE / 2f;
    private static final int[][] NEIGHBORS = {
        {-1, 0}, {1, 0}, {0, -1}, {0, 1},
        {-1, -1}, {-1, 1}, {1, -1}, {1, 1}
    };

    private Pathfinder() {
    }

    public static List<Vector2> findPath(
        BattlefieldMap map,
        CollisionSystem collisionSystem,
        float startX,
        float startY,
        float targetX,
        float targetY
    ) {
        int gridWidth = map.getWidth() * 2;
        int gridHeight = map.getHeight() * 2;
        int startColumn = cell(startX, gridWidth);
        int startRow = cell(startY, gridHeight);
        int targetColumn = cell(targetX, gridWidth);
        int targetRow = cell(targetY, gridHeight);
        int size = gridWidth * gridHeight;
        float[] costs = new float[size];
        int[] previous = new int[size];
        boolean[] closed = new boolean[size];
        java.util.Arrays.fill(costs, Float.POSITIVE_INFINITY);
        java.util.Arrays.fill(previous, -1);

        int start = index(startColumn, startRow, gridWidth);
        int target = index(targetColumn, targetRow, gridWidth);
        if (!navigable(startColumn, startRow, map, collisionSystem)
            || !navigable(targetColumn, targetRow, map, collisionSystem)) {
            return List.of();
        }

        PriorityQueue<Node> open = new PriorityQueue<>(Comparator.comparingDouble(Node::priority));
        costs[start] = 0f;
        open.add(new Node(startColumn, startRow, heuristic(startColumn, startRow, targetColumn, targetRow)));

        while (!open.isEmpty()) {
            Node current = open.poll();
            int currentIndex = index(current.column(), current.row(), gridWidth);
            if (closed[currentIndex]) {
                continue;
            }
            if (currentIndex == target) {
                return reconstruct(map, previous, start, target);
            }
            closed[currentIndex] = true;

            for (int[] neighbor : NEIGHBORS) {
                int nextColumn = current.column() + neighbor[0];
                int nextRow = current.row() + neighbor[1];
                if (!navigable(nextColumn, nextRow, map, collisionSystem)
                    || !canTravel(current.column(), current.row(), nextColumn, nextRow, map, collisionSystem)) {
                    continue;
                }
                int nextIndex = index(nextColumn, nextRow, gridWidth);
                if (closed[nextIndex]) {
                    continue;
                }
                float movementCost = neighbor[0] == 0 || neighbor[1] == 0 ? 1f : 1.41421356f;
                float candidateCost = costs[currentIndex] + movementCost;
                if (candidateCost >= costs[nextIndex]) {
                    continue;
                }
                costs[nextIndex] = candidateCost;
                previous[nextIndex] = currentIndex;
                open.add(new Node(
                    nextColumn,
                    nextRow,
                    candidateCost + heuristic(nextColumn, nextRow, targetColumn, targetRow)
                ));
            }
        }
        return List.of();
    }

    private static boolean canTravel(
        int fromColumn,
        int fromRow,
        int toColumn,
        int toRow,
        BattlefieldMap map,
        CollisionSystem collisionSystem
    ) {
        float fromX = (fromColumn + 0.5f) * NAVIGATION_CELL_SIZE;
        float fromY = (fromRow + 0.5f) * NAVIGATION_CELL_SIZE;
        float toX = (toColumn + 0.5f) * NAVIGATION_CELL_SIZE;
        float toY = (toRow + 0.5f) * NAVIGATION_CELL_SIZE;
        int steps = 10;
        for (int step = 1; step <= steps; step++) {
            float fraction = (float) step / steps;
            if (!collisionSystem.canOccupy(
                fromX + (toX - fromX) * fraction,
                fromY + (toY - fromY) * fraction,
                35f
            )) {
                return false;
            }
        }
        return true;
    }

    private static boolean navigable(int column, int row, BattlefieldMap map, CollisionSystem collisionSystem) {
        float x = (column + 0.5f) * NAVIGATION_CELL_SIZE;
        float y = (row + 0.5f) * NAVIGATION_CELL_SIZE;
        if (x < 0f || y < 0f || x > map.getPixelWidth() || y > map.getPixelHeight()) {
            return false;
        }
        return collisionSystem.canOccupy(x, y, 35f);
    }

    private static List<Vector2> reconstruct(BattlefieldMap map, int[] previous, int start, int target) {
        List<Vector2> path = new ArrayList<>();
        for (int current = target; current != -1; current = previous[current]) {
            int gridWidth = map.getWidth() * 2;
            int column = current % gridWidth;
            int row = current / gridWidth;
            path.add(new Vector2(
                (column + 0.5f) * NAVIGATION_CELL_SIZE,
                (row + 0.5f) * NAVIGATION_CELL_SIZE
            ));
            if (current == start) {
                break;
            }
        }
        Collections.reverse(path);
        return path;
    }

    private static int cell(float coordinate, int gridCells) {
        return Math.max(0, Math.min(gridCells - 1, (int) (coordinate / NAVIGATION_CELL_SIZE)));
    }

    private static int index(int column, int row, int width) {
        return row * width + column;
    }

    private static float heuristic(int x, int y, int targetX, int targetY) {
        return (float) Math.hypot(targetX - x, targetY - y);
    }

    private record Node(int column, int row, float priority) {
    }
}
