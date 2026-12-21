package com.tankbattle.render;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector3;
import com.tankbattle.GameWorld;
import com.tankbattle.GameState;
import com.tankbattle.EnemyTank;
import com.tankbattle.EnemyType;
import com.tankbattle.PlayerTank;
import com.tankbattle.Tank;
import com.tankbattle.combat.Bullet;
import com.tankbattle.combat.ImpactEffect;
import com.tankbattle.map.BattlefieldMap;
import com.tankbattle.map.TileType;

public class BattlefieldRenderer {
    private final OrthographicCamera camera;
    private final ShapeRenderer shapeRenderer;
    private final SpriteBatch spriteBatch;
    private final BitmapFont font;
    private final GlyphLayout glyphLayout = new GlyphLayout();
    private final Matrix4 worldTransform = new Matrix4();
    private final Matrix4 tankTransform = new Matrix4();

    public BattlefieldRenderer(OrthographicCamera camera) {
        this.camera = camera;
        shapeRenderer = new ShapeRenderer();
        spriteBatch = new SpriteBatch();
        font = new BitmapFont();
        font.getData().setScale(1.25f);
    }

    public void render(GameWorld gameWorld) {
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.setTransformMatrix(worldTransform.idt());
        drawBattlefield(gameWorld.getMap());
        drawTank(gameWorld.getPlayerTank());
        for (EnemyTank enemy : gameWorld.getEnemies()) {
            drawTank(enemy);
        }
        drawCombat(gameWorld);
        drawHud(gameWorld);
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

    private void drawTank(Tank tank) {
        tankTransform.idt()
            .translate(tank.getX(), tank.getY(), 0f)
            .rotate(Vector3.Z, tank.getRotationDegrees());
        shapeRenderer.setTransformMatrix(tankTransform);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.12f, 0.16f, 0.12f, 1f);
        shapeRenderer.rect(-21f, -28f, 12f, 56f);
        shapeRenderer.rect(9f, -28f, 12f, 56f);

        Color bodyColor = tank instanceof EnemyTank enemy ? enemyColor(enemy.getType()) : new Color(0.19f, 0.55f, 0.22f, 1f);
        shapeRenderer.setColor(bodyColor);
        shapeRenderer.rect(-15f, -22f, 30f, 44f);

        shapeRenderer.setColor(0.14f, 0.35f, 0.16f, 1f);
        shapeRenderer.rect(-4f, 0f, 8f, 27f);
        shapeRenderer.setColor(bodyColor.cpy().lerp(Color.WHITE, 0.18f));
        shapeRenderer.circle(0f, 0f, 11f, 24);
        shapeRenderer.end();

        shapeRenderer.setTransformMatrix(worldTransform.idt());
        if (tank instanceof EnemyTank) {
            drawHealthBar(tank);
        }
    }

    private Color enemyColor(EnemyType type) {
        return switch (type) {
            case SCOUT -> new Color(0.22f, 0.72f, 0.75f, 1f);
            case STANDARD -> new Color(0.83f, 0.57f, 0.18f, 1f);
            case HEAVY -> new Color(0.72f, 0.23f, 0.25f, 1f);
        };
    }

    private void drawHealthBar(Tank tank) {
        float width = 46f;
        float height = 5f;
        float x = tank.getX() - width / 2f;
        float y = tank.getY() + Tank.BOUNDING_RADIUS + 7f;
        float healthRatio = tank.getHealth() / tank.getMaximumHealth();
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.12f, 0.08f, 0.08f, 1f);
        shapeRenderer.rect(x, y, width, height);
        shapeRenderer.setColor(0.20f, 0.82f, 0.27f, 1f);
        shapeRenderer.rect(x, y, width * healthRatio, height);
        shapeRenderer.end();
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

    private void drawHud(GameWorld gameWorld) {
        spriteBatch.setProjectionMatrix(camera.combined);
        spriteBatch.begin();
        font.setColor(Color.WHITE);
        font.draw(
            spriteBatch,
            "HP: " + (int) Math.ceil(gameWorld.getPlayerTank().getHealth()) + " / "
                + gameWorld.getPlayerTank().getMaximumHealth()
                + "     Level: " + gameWorld.getCurrentLevelNumber() + " / " + gameWorld.getLevelCount()
                + "     Score: " + gameWorld.getScore()
                + "     Enemies: " + gameWorld.getRemainingEnemies(),
            18f,
            gameWorld.getMap().getPixelHeight() - 18f
        );

        String message = switch (gameWorld.getState()) {
            case PLAYING -> null;
            case PAUSED -> "PAUSED  -  Press ESC to resume";
            case LEVEL_COMPLETE -> "LEVEL COMPLETE";
            case GAME_OVER -> "GAME OVER  -  Press R to restart";
            case VICTORY -> "VICTORY  -  Press R to restart";
        };
        if (message != null) {
            glyphLayout.setText(font, message);
            font.setColor(gameWorld.getState() == GameState.GAME_OVER ? Color.SCARLET : Color.WHITE);
            font.draw(
                spriteBatch,
                message,
                Math.max(12f, (gameWorld.getMap().getPixelWidth() - glyphLayout.width) / 2f),
                gameWorld.getMap().getPixelHeight() / 2f
            );
        }
        spriteBatch.end();
    }

    public void dispose() {
        shapeRenderer.dispose();
        spriteBatch.dispose();
        font.dispose();
    }
}
