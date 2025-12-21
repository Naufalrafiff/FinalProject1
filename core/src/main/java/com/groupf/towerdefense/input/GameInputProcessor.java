package com.groupf.towerdefense.input;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.math.Vector2;
import com.groupf.towerdefense.GameManager;
import com.groupf.towerdefense.GameMode;
import com.groupf.towerdefense.tower.Tower;
import com.groupf.towerdefense.tower.TowerType;
import com.groupf.towerdefense.tower.TowerUpgradeType;
import com.groupf.towerdefense.ui.Hud;

public class GameInputProcessor extends InputAdapter {
    private final GameManager manager = GameManager.getInstance();
    private final Hud hud;

    public GameInputProcessor(Hud hud) {
        this.hud = hud;
    }

    @Override
    public boolean keyDown(int keycode) {
        if (keycode == Input.Keys.P) {
            manager.togglePause();
            return true;
        }
        if (keycode == Input.Keys.NUM_1) {
            manager.selectTowerType(TowerType.AGIB);
            return true;
        }
        if (keycode == Input.Keys.NUM_2) {
            manager.selectTowerType(TowerType.OPAM);
            return true;
        }
        if (keycode == Input.Keys.NUM_3) {
            manager.selectTowerType(TowerType.RISYAD);
            return true;
        }
        if (keycode == Input.Keys.U) {
            manager.queueUpgradeSelectedTower(TowerUpgradeType.DAMAGE);
            return true;
        }
        if (keycode == Input.Keys.I) {
            manager.queueUpgradeSelectedTower(TowerUpgradeType.SPEED);
            return true;
        }
        if (keycode == Input.Keys.T) {
            manager.handleTowerTargetCycle();
            return true;
        }
        if (keycode == Input.Keys.L) {
            manager.startLevelCampaign();
            return true;
        }
        if (keycode == Input.Keys.SPACE) {
            if (manager.getMode() == GameMode.NONE) {
                manager.startLevelCampaign();
            } else if (!manager.isPlaying()) {
                manager.togglePause();
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        if (button != Input.Buttons.LEFT) {
            return false;
        }

        if (hud.handleTouchScreen(screenX, screenY)) {
            return true;
        }

        if (!manager.isInteractive()) {
            return false;
        }

        Vector2 world = screenToWorld(screenX, screenY);
        for (Tower tower : manager.getTowers()) {
            if (tower.getPosition().dst(world) < 32f) {
                manager.selectTowerAt(world);
                return true;
            }
        }
        if (manager.isPlaying()) {
            manager.queuePlaceTowerCommand(world);
            return true;
        }
        return false;
    }

    private Vector2 screenToWorld(int screenX, int screenY) {
        return new Vector2(screenX, Gdx.graphics.getHeight() - screenY);
    }
}
