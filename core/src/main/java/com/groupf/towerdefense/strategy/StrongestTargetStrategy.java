package com.groupf.towerdefense.strategy;

import java.util.List;

import com.groupf.towerdefense.entities.Enemy;

public class StrongestTargetStrategy implements TowerTargetStrategy {
    @Override
    public Enemy selectTarget(List<Enemy> enemies, float towerX, float towerY, float rangeSquared) {
        Enemy strongest = null;
        float highestHealth = -1f;
        for (Enemy enemy : enemies) {
            if (enemy.isDead()) {
                continue;
            }
            float dst2 = enemy.getPosition().dst2(towerX, towerY);
            if (dst2 <= rangeSquared && enemy.getHealth() > highestHealth) {
                strongest = enemy;
                highestHealth = enemy.getHealth();
            }
        }
        return strongest;
    }

    @Override
    public String getName() {
        return "Strongest";
    }
}
