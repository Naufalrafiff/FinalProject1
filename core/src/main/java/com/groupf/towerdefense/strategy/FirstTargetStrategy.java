package com.groupf.towerdefense.strategy;

import java.util.List;

import com.groupf.towerdefense.entities.Enemy;

public class FirstTargetStrategy implements TowerTargetStrategy {
    @Override
    public Enemy selectTarget(List<Enemy> enemies, float towerX, float towerY, float rangeSquared) {
        Enemy furthest = null;
        float maxProgress = -1f;
        for (Enemy enemy : enemies) {
            if (enemy.isDead()) {
                continue;
            }
            float dst2 = enemy.getPosition().dst2(towerX, towerY);
            if (dst2 <= rangeSquared && enemy.getProgress() > maxProgress) {
                maxProgress = enemy.getProgress();
                furthest = enemy;
            }
        }
        return furthest;
    }

    @Override
    public String getName() {
        return "First";
    }
}
