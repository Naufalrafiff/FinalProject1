package com.groupf.towerdefense.factory;

import com.badlogic.gdx.math.Vector2;
import com.groupf.towerdefense.tower.Tower;
import com.groupf.towerdefense.tower.TowerType;

public class TowerFactory {
    public Tower createTower(TowerType type, Vector2 position) {
        return new Tower(type, position.x, position.y);
    }
}
