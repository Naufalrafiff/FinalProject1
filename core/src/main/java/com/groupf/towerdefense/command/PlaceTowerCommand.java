package com.groupf.towerdefense.command;

import com.badlogic.gdx.math.Vector2;
import com.groupf.towerdefense.GameManager;
import com.groupf.towerdefense.tower.TowerType;

public class PlaceTowerCommand implements GameCommand {
    private final TowerType towerType;
    private final Vector2 location;

    public PlaceTowerCommand(TowerType towerType, Vector2 location) {
        this.towerType = towerType;
        this.location = new Vector2(location);
    }

    @Override
    public void execute() {
        GameManager.getInstance().placeTower(towerType, location);
    }
}
