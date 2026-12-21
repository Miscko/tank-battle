package com.tankbattle.input;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.tankbattle.PlayerTank;
import com.tankbattle.map.CollisionSystem;

public class PlayerInput {
    public void update(PlayerTank playerTank, CollisionSystem collisionSystem, float deltaTime) {
        float directionX = 0f;
        float directionY = 0f;

        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            directionX -= 1f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            directionX += 1f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.W) || Gdx.input.isKeyPressed(Input.Keys.UP)) {
            directionY += 1f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            directionY -= 1f;
        }

        playerTank.move(directionX, directionY, deltaTime, collisionSystem);
    }

    public boolean isShooting() {
        return Gdx.input.isKeyPressed(Input.Keys.SPACE);
    }
}
