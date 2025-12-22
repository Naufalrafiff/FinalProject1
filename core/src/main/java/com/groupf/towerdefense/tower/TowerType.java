package com.groupf.towerdefense.tower;

public enum TowerType {
    AGIB("Agib", "agib.png", 28f, 190f, 0.75f, 360f, 100, 9f, 0.18f, 70, 60),
    OPAM("Opam", "opam.png", 40f, 210f, 1.1f, 420f, 150, 12f, 0.22f, 95, 85),
    RISYAD("Risyad", "risyad.png", 55f, 230f, 1.6f, 500f, 200, 15f, 0.28f, 120, 105);

    private final String displayName;
    private final String texturePath;
    private final float damage;
    private final float range;
    private final float fireRate;
    private final float projectileSpeed;
    private final int cost;
    private final float damageUpgradeBonus;
    private final float speedUpgradeBonus;
    private final int damageUpgradeCost;
    private final int speedUpgradeCost;

    TowerType(String displayName, String texturePath, float damage, float range, float fireRate, float projectileSpeed, int cost,
              float damageUpgradeBonus, float speedUpgradeBonus, int damageUpgradeCost, int speedUpgradeCost) {
        this.displayName = displayName;
        this.texturePath = texturePath;
        this.damage = damage;
        this.range = range;
        this.fireRate = fireRate;
        this.projectileSpeed = projectileSpeed;
        this.cost = cost;
        this.damageUpgradeBonus = damageUpgradeBonus;
        this.speedUpgradeBonus = speedUpgradeBonus;
        this.damageUpgradeCost = damageUpgradeCost;
        this.speedUpgradeCost = speedUpgradeCost;
    }

    public String getTexturePath() {
        return texturePath;
    }

    public String getDisplayName() {
        return displayName;
    }

    public float getDamage() {
        return damage;
    }

    public float getRange() {
        return range;
    }

    public float getFireRate() {
        return fireRate;
    }

    public float getProjectileSpeed() {
        return projectileSpeed;
    }

    public int getCost() {
        return cost;
    }

    public float getDamageUpgradeBonus() {
        return damageUpgradeBonus;
    }

    public float getSpeedUpgradeBonus() {
        return speedUpgradeBonus;
    }

    public int getDamageUpgradeCost() {
        return damageUpgradeCost;
    }

    public int getSpeedUpgradeCost() {
        return speedUpgradeCost;
    }
}
