package com.tankbattle;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.tankbattle.input.PlayerInput;
import com.tankbattle.render.BattlefieldRenderer;

public class TankBattleGame extends ApplicationAdapter {
    private FitViewport viewport;
    private GameWorld gameWorld;
    private PlayerInput playerInput;
    private BattlefieldRenderer battlefieldRenderer;

    @Override
    public void create() {
        gameWorld = new GameWorld(new LevelManager());

        OrthographicCamera camera = new OrthographicCamera();
        viewport = new FitViewport(
            gameWorld.getMap().getPixelWidth(),
            gameWorld.getMap().getPixelHeight(),
            camera
        );
        viewport.apply(true);

        playerInput = new PlayerInput();
        battlefieldRenderer = new BattlefieldRenderer(camera);
    }

    @Override
    public void render() {
        float deltaTime = Gdx.graphics.getDeltaTime();
        gameWorld.update(playerInput, deltaTime);

        ScreenUtils.clear(0.06f, 0.08f, 0.07f, 1f);
        battlefieldRenderer.render(gameWorld);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        battlefieldRenderer.dispose();
    }
}
