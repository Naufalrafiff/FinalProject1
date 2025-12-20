package com.groupf.towerdefense.command;

import com.groupf.towerdefense.GameManager;
import com.groupf.towerdefense.tower.Tower;
import com.groupf.towerdefense.tower.TowerUpgradeType;

public class UpgradeTowerCommand implements GameCommand {
    private final Tower tower;
    private final TowerUpgradeType upgradeType;

    public UpgradeTowerCommand(Tower tower, TowerUpgradeType upgradeType) {
        this.tower = tower;
        this.upgradeType = upgradeType;
    }

    @Override
    public void execute() {
        GameManager.getInstance().upgradeTower(tower, upgradeType);
    }
}
