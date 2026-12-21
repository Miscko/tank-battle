package com.tankbattle;

import com.tankbattle.combat.ShootingSystem;
import com.tankbattle.input.PlayerInput;
import com.tankbattle.map.BattlefieldMap;
import com.tankbattle.map.CollisionSystem;
import com.tankbattle.map.LoadedLevel;

public class GameWorld {
    private final PlayerTank playerTank;
    private final BattlefieldMap map;
    private final CollisionSystem collisionSystem;
    private final ShootingSystem shootingSystem;

    public GameWorld(LoadedLevel level) {
        map = level.map();
        collisionSystem = new CollisionSystem(map);
        playerTank = new PlayerTank(level.spawnX(), level.spawnY());
        shootingSystem = new ShootingSystem();
    }

    public void update(PlayerInput playerInput, float deltaTime) {
        playerInput.update(playerTank, collisionSystem, deltaTime);
        shootingSystem.update(deltaTime, playerTank, playerInput.isShooting(), collisionSystem);
    }

    public PlayerTank getPlayerTank() {
        return playerTank;
    }

    public BattlefieldMap getMap() {
        return map;
    }

    public ShootingSystem getShootingSystem() {
        return shootingSystem;
    }
}
