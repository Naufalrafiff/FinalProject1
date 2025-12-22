package com.groupf.towerdefense.state;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.groupf.towerdefense.GameManager;

public class StartState implements GameState {
    @Override
    public void enter(GameManager manager) {
        manager.resetGame();
    }

    @Override
    public void update(GameManager manager, float delta) {
        // Waiting for player to start; no game logic here.
    }

    @Override
    public void render(GameManager manager, SpriteBatch batch) {
        manager.renderWorld(batch);
    }

    @Override
    public void exit(GameManager manager) {
        // Nothing to clean up.
    }
}
