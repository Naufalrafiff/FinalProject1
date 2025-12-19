package com.groupf.towerdefense.state;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.groupf.towerdefense.GameManager;

public interface GameState {
    void enter(GameManager manager);

    void update(GameManager manager, float delta);

    void render(GameManager manager, SpriteBatch batch);

    void exit(GameManager manager);
}
