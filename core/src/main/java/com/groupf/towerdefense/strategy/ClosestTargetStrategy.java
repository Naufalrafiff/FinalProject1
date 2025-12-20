package com.groupf.towerdefense.strategy;

import java.util.List;

import com.groupf.towerdefense.entities.Enemy;

public class ClosestTargetStrategy implements TowerTargetStrategy {
    @Override
    public Enemy selectTarget(List<Enemy> enemies, float towerX, float towerY, float rangeSquared) {
        Enemy closest = null;
        float bestDistance = Float.MAX_VALUE;
        for (Enemy enemy : enemies) {
            if (enemy.isDead()) {
                continue;
            }
            float dst2 = enemy.getPosition().dst2(towerX, towerY);
            if (dst2 <= rangeSquared && dst2 < bestDistance) {
                bestDistance = dst2;
                closest = enemy;
            }
        }
        return closest;
    }

    @Override
    public String getName() {
        return "Nearest";
    }
}
