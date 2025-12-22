package com.groupf.towerdefense.state;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.groupf.towerdefense.GameManager;

public class MenuState implements GameState {
    @Override
    public void enter(GameManager manager) {
        manager.resetGame();
        manager.announceModeMessage("Choose your challenge");
        manager.announceStateLabel("Select Level");
    }

    @Override
    public void update(GameManager manager, float delta) {
        // Menu is static; interactions handled via input processor.
    }

    @Override
    public void render(GameManager manager, SpriteBatch batch) {
        // Menu visuals handled by HUD.
    }

    @Override
    public void exit(GameManager manager) {
        // Nothing to clean up.
    }
}
