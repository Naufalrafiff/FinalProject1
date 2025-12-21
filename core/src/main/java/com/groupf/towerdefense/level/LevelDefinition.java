package com.groupf.towerdefense.level;

public class LevelDefinition {
    private final String name;
    private final int totalWaves;
    private final float speedMultiplier;
    private final float healthMultiplier;

    public LevelDefinition(String name, int totalWaves, float speedMultiplier, float healthMultiplier) {
        this.name = name;
        this.totalWaves = totalWaves;
        this.speedMultiplier = speedMultiplier;
        this.healthMultiplier = healthMultiplier;
    }

    public String getName() {
        return name;
    }

    public int getTotalWaves() {
        return totalWaves;
    }

    public float getSpeedMultiplier() {
        return speedMultiplier;
    }

    public float getHealthMultiplier() {
        return healthMultiplier;
    }
}
