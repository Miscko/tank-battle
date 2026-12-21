package com.tankbattle.render;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector3;
import com.tankbattle.GameWorld;
import com.tankbattle.PlayerTank;
import com.tankbattle.combat.Bullet;
import com.tankbattle.combat.ImpactEffect;
import com.tankbattle.map.BattlefieldMap;
import com.tankbattle.map.TileType;

public class BattlefieldRenderer {
    private final OrthographicCamera camera;
    private final ShapeRenderer shapeRenderer;
    private final Matrix4 worldTransform = new Matrix4();
    private final Matrix4 tankTransform = new Matrix4();

    public BattlefieldRenderer(OrthographicCamera camera) {
        this.camera = camera;
        shapeRenderer = new ShapeRenderer();
    }

    public void render(GameWorld gameWorld) {
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.setTransformMatrix(worldTransform.idt());
        drawBattlefield(gameWorld.getMap());
        drawPlayerTank(gameWorld.getPlayerTank());
        drawCombat(gameWorld);
    }

    private void drawBattlefield(BattlefieldMap map) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (int row = 0; row < map.getHeight(); row++) {
            for (int column = 0; column < map.getWidth(); column++) {
                drawTile(map, column, row);
            }
        }
        shapeRenderer.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        for (int row = 0; row < map.getHeight(); row++) {
            for (int column = 0; column < map.getWidth(); column++) {
                drawTileDetails(map, column, row);
            }
        }
        shapeRenderer.end();
    }

    private void drawTile(BattlefieldMap map, int column, int row) {
        float tileSize = BattlefieldMap.TILE_SIZE;
        float x = column * tileSize;
        float y = (map.getHeight() - row - 1) * tileSize;

        switch (map.getTile(column, row)) {
            case EMPTY -> shapeRenderer.setColor(0.19f, 0.25f, 0.18f, 1f);
            case BRICK -> shapeRenderer.setColor(0.56f, 0.25f, 0.16f, 1f);
            case STEEL -> shapeRenderer.setColor(0.40f, 0.44f, 0.45f, 1f);
            case WATER -> shapeRenderer.setColor(0.12f, 0.31f, 0.48f, 1f);
        }
        shapeRenderer.rect(x, y, tileSize, tileSize);
    }

    private void drawTileDetails(BattlefieldMap map, int column, int row) {
        float tileSize = BattlefieldMap.TILE_SIZE;
        float x = column * tileSize;
        float y = (map.getHeight() - row - 1) * tileSize;
        TileType tile = map.getTile(column, row);

        if (tile == TileType.EMPTY) {
            shapeRenderer.setColor(0.23f, 0.29f, 0.22f, 1f);
            shapeRenderer.rect(x, y, tileSize, tileSize);
        } else if (tile == TileType.BRICK) {
            shapeRenderer.setColor(0.72f, 0.39f, 0.25f, 1f);
            shapeRenderer.rect(x + 2f, y + 2f, tileSize - 4f, tileSize - 4f);
            shapeRenderer.line(x + 2f, y + tileSize / 2f, x + tileSize - 2f, y + tileSize / 2f);
            shapeRenderer.line(x + tileSize / 2f, y + 2f, x + tileSize / 2f, y + tileSize / 2f);
            shapeRenderer.line(x + tileSize / 4f, y + tileSize / 2f, x + tileSize / 4f, y + tileSize - 2f);
            shapeRenderer.line(x + tileSize * 3f / 4f, y + tileSize / 2f, x + tileSize * 3f / 4f, y + tileSize - 2f);
        } else if (tile == TileType.STEEL) {
            shapeRenderer.setColor(0.64f, 0.68f, 0.68f, 1f);
            shapeRenderer.rect(x + 3f, y + 3f, tileSize - 6f, tileSize - 6f);
            shapeRenderer.line(x + 6f, y + 6f, x + tileSize - 6f, y + tileSize - 6f);
            shapeRenderer.line(x + tileSize - 6f, y + 6f, x + 6f, y + tileSize - 6f);
        } else {
            shapeRenderer.setColor(0.22f, 0.46f, 0.64f, 1f);
            shapeRenderer.line(x + 4f, y + tileSize / 3f, x + tileSize - 4f, y + tileSize / 3f);
            shapeRenderer.line(x + 4f, y + tileSize * 2f / 3f, x + tileSize - 4f, y + tileSize * 2f / 3f);
        }
    }

    private void drawPlayerTank(PlayerTank tank) {
        tankTransform.idt()
            .translate(tank.getX(), tank.getY(), 0f)
            .rotate(Vector3.Z, tank.getRotationDegrees());
        shapeRenderer.setTransformMatrix(tankTransform);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.12f, 0.16f, 0.12f, 1f);
        shapeRenderer.rect(-21f, -28f, 12f, 56f);
        shapeRenderer.rect(9f, -28f, 12f, 56f);

        shapeRenderer.setColor(0.19f, 0.55f, 0.22f, 1f);
        shapeRenderer.rect(-15f, -22f, 30f, 44f);

        shapeRenderer.setColor(0.14f, 0.35f, 0.16f, 1f);
        shapeRenderer.rect(-4f, 0f, 8f, 27f);
        shapeRenderer.setColor(0.28f, 0.68f, 0.29f, 1f);
        shapeRenderer.circle(0f, 0f, 11f, 24);
        shapeRenderer.end();

        shapeRenderer.setTransformMatrix(worldTransform.idt());
    }

    private void drawCombat(GameWorld gameWorld) {
        shapeRenderer.setTransformMatrix(worldTransform.idt());
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(1f, 0.86f, 0.32f, 1f);
        for (Bullet bullet : gameWorld.getShootingSystem().getBullets()) {
            shapeRenderer.circle(bullet.getX(), bullet.getY(), bullet.getRadius(), 12);
        }
        shapeRenderer.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        for (ImpactEffect effect : gameWorld.getShootingSystem().getImpactEffects()) {
            float radius = 3f + effect.getProgress() * 9f;
            shapeRenderer.setColor(1f, 0.62f, 0.2f, 1f - effect.getProgress());
            shapeRenderer.circle(effect.getX(), effect.getY(), radius, 16);
        }
        shapeRenderer.end();
    }

    public void dispose() {
        shapeRenderer.dispose();
    }
}
