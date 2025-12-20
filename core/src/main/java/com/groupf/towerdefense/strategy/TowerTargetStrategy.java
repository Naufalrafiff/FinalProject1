package com.groupf.towerdefense.strategy;

import java.util.List;

import com.groupf.towerdefense.entities.Enemy;

public interface TowerTargetStrategy {
    Enemy selectTarget(List<Enemy> enemies, float towerX, float towerY, float rangeSquared);

    String getName();
}
