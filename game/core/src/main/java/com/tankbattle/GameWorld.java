package com.tankbattle;

import com.tankbattle.combat.ProjectileOwner;
import com.tankbattle.combat.ShootingSystem;
import com.tankbattle.input.GameInput;
import com.tankbattle.input.PlayerInput;
import com.tankbattle.map.BattlefieldMap;
import com.tankbattle.map.CollisionSystem;
import com.tankbattle.map.EnemySpawn;
import com.tankbattle.map.LoadedLevel;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class GameWorld {
    private static final float LEVEL_COMPLETE_DELAY = 1.5f;

    private final ShootingSystem shootingSystem = new ShootingSystem();
    private final List<EnemyTank> enemies = new ArrayList<>();
    private LevelManager levelManager;
    private LoadedLevel restartLevel;
    private PlayerTank playerTank;
    private BattlefieldMap map;
    private CollisionSystem collisionSystem;
    private GameState state = GameState.PLAYING;
    private int score;
    private int currentLevelNumber = 1;
    private int levelCount = 1;
    private float levelCompleteTimer;

    public GameWorld(LoadedLevel level) {
        restartLevel = copyLevel(level);
        installLevel(level);
    }

    public GameWorld(LevelManager levelManager) {
        this.levelManager = levelManager;
        levelCount = levelManager.getLevelCount();
        LoadedLevel firstLevel = levelManager.start();
        currentLevelNumber = levelManager.getCurrentLevelNumber();
        restartLevel = copyLevel(firstLevel);
        installLevel(firstLevel);
    }

    public void update(PlayerInput playerInput, float deltaTime) {
        update(playerInput.poll(), deltaTime);
    }

    public void update(GameInput input, float deltaTime) {
        if (input.restartPressed() && (state == GameState.GAME_OVER || state == GameState.VICTORY)) {
            restart();
            return;
        }

        if (input.pausePressed()) {
            if (state == GameState.PLAYING) {
                state = GameState.PAUSED;
            } else if (state == GameState.PAUSED) {
                state = GameState.PLAYING;
            }
        }

        if (state == GameState.PAUSED || state == GameState.GAME_OVER || state == GameState.VICTORY) {
            return;
        }
        if (state == GameState.LEVEL_COMPLETE) {
            levelCompleteTimer -= deltaTime;
            if (levelCompleteTimer <= 0f) {
                advanceLevel();
            }
            return;
        }

        playerTank.move(input.movementX(), input.movementY(), deltaTime, collisionSystem, enemies);
        List<Tank> tanks = getLivingTanks();
        List<ProjectileOwner> firingOwners = new ArrayList<>();
        if (input.shooting() && playerTank.isAlive()) {
            firingOwners.add(playerTank);
        }

        for (EnemyTank enemy : enemies) {
            if (!enemy.isAlive()) {
                continue;
            }
            Collection<Tank> otherTanks = getLivingTanksExcept(enemy);
            if (enemy.getAi().update(enemy, playerTank, collisionSystem, map, otherTanks, deltaTime)) {
                firingOwners.add(enemy);
            }
        }

        shootingSystem.update(deltaTime, collisionSystem, tanks, firingOwners, this::onTankDestroyed);
        enemies.removeIf(enemy -> !enemy.isAlive());

        if (!playerTank.isAlive()) {
            state = GameState.GAME_OVER;
        } else if (enemies.isEmpty()) {
            state = GameState.LEVEL_COMPLETE;
            levelCompleteTimer = LEVEL_COMPLETE_DELAY;
        }
    }

    private void onTankDestroyed(Tank tank) {
        if (tank instanceof EnemyTank enemyTank) {
            score += enemyTank.getScoreReward();
        } else if (tank == playerTank) {
            state = GameState.GAME_OVER;
        }
    }

    private void advanceLevel() {
        LoadedLevel nextLevel = levelManager == null ? null : levelManager.advance();
        if (nextLevel == null) {
            state = GameState.VICTORY;
            return;
        }
        currentLevelNumber = levelManager.getCurrentLevelNumber();
        installLevel(nextLevel);
        shootingSystem.clear();
        state = GameState.PLAYING;
    }

    private void restart() {
        score = 0;
        shootingSystem.clear();
        if (levelManager == null) {
            installLevel(copyLevel(restartLevel));
            currentLevelNumber = 1;
        } else {
            LoadedLevel firstLevel = levelManager.restart();
            currentLevelNumber = levelManager.getCurrentLevelNumber();
            restartLevel = copyLevel(firstLevel);
            installLevel(firstLevel);
        }
        state = GameState.PLAYING;
        levelCompleteTimer = 0f;
    }

    private void installLevel(LoadedLevel level) {
        map = level.map();
        collisionSystem = new CollisionSystem(map);
        if (playerTank == null) {
            playerTank = new PlayerTank(level.spawnX(), level.spawnY());
        } else {
            playerTank.setPosition(level.spawnX(), level.spawnY());
            playerTank.restoreHealth();
        }
        enemies.clear();
        for (EnemySpawn spawn : level.enemySpawns()) {
            enemies.add(new EnemyTank(spawn.type(), spawn.x(), spawn.y()));
        }
    }

    private List<Tank> getLivingTanks() {
        List<Tank> tanks = new ArrayList<>(enemies.size() + 1);
        if (playerTank.isAlive()) {
            tanks.add(playerTank);
        }
        for (EnemyTank enemy : enemies) {
            if (enemy.isAlive()) {
                tanks.add(enemy);
            }
        }
        return tanks;
    }

    private List<Tank> getLivingTanksExcept(Tank excludedTank) {
        List<Tank> tanks = getLivingTanks();
        tanks.remove(excludedTank);
        return tanks;
    }

    private LoadedLevel copyLevel(LoadedLevel level) {
        return new LoadedLevel(
            level.map().copy(),
            level.spawnX(),
            level.spawnY(),
            level.enemySpawns()
        );
    }

    public PlayerTank getPlayerTank() {
        return playerTank;
    }

    public List<EnemyTank> getEnemies() {
        return List.copyOf(enemies);
    }

    public BattlefieldMap getMap() {
        return map;
    }

    public ShootingSystem getShootingSystem() {
        return shootingSystem;
    }

    public GameState getState() {
        return state;
    }

    public int getScore() {
        return score;
    }

    public int getCurrentLevelNumber() {
        return currentLevelNumber;
    }

    public int getLevelCount() {
        return levelCount;
    }

    public int getRemainingEnemies() {
        return enemies.size();
    }
}
