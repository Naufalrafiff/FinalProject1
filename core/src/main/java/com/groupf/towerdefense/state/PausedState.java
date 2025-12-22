package com.groupf.towerdefense.state;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.groupf.towerdefense.GameManager;

public class PausedState implements GameState {
    @Override
    public void enter(GameManager manager) {
        // Nothing special on pause.
    }

    @Override
    public void update(GameManager manager, float delta) {
        // Intentionally left blank to freeze gameplay.
    }

    @Override
    public void render(GameManager manager, SpriteBatch batch) {
        manager.renderWorld(batch);
    }

    @Override
    public void exit(GameManager manager) {
        // No teardown necessary.
    }
}
