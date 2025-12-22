package com.groupf.towerdefense.state;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.groupf.towerdefense.GameManager;

public class PlayingState implements GameState {
    @Override
    public void enter(GameManager manager) {
        manager.startWaveIfNecessary();
    }

    @Override
    public void update(GameManager manager, float delta) {
        manager.updateWaveTimer(delta);
        manager.updateWorld(delta);
    }

    @Override
    public void render(GameManager manager, SpriteBatch batch) {
        manager.renderWorld(batch);
    }

    @Override
    public void exit(GameManager manager) {
        // No special teardown
    }
}
