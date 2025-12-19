package com.groupf.towerdefense.tower;

import java.util.List;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.groupf.towerdefense.assets.GameAssetManager;
import com.groupf.towerdefense.entities.Enemy;
import com.groupf.towerdefense.entities.GameObject;
import com.groupf.towerdefense.entities.Projectile;
import com.groupf.towerdefense.pool.ProjectilePool;

public class Tower extends GameObject {
    private static final TargetMode[] MODES = TargetMode.values();

    private final TowerType type;
    private final Texture texture;
    private TargetMode targetMode = TargetMode.NEAREST;
    private float cooldown;
    private int damageLevel;
    private int speedLevel;
    private int modeIndex = 0;

    public Tower(TowerType type, float x, float y) {
        super(x, y);
        this.type = type;
        this.texture = GameAssetManager.getInstance().getTexture(type.getTexturePath());
    }

    @Override
    public void update(float delta) {
        cooldown += delta;
    }

    public void update(float delta, List<Enemy> enemies, List<Projectile> activeProjectiles, ProjectilePool projectilePool) {
        update(delta);
        Enemy target = targetMode.selectTarget(enemies, position, getRangeSquared());
        if (target == null) {
            return;
        }

        float requiredDelay = 1f / getFireRate();
        if (cooldown >= requiredDelay) {
            cooldown = 0f;
            Projectile projectile = projectilePool.obtain();
            projectile.init(new Vector2(position), target, type.getProjectileSpeed(), getDamage());
            activeProjectiles.add(projectile);
        }
    }

    @Override
    public void render(SpriteBatch batch) {
        float size = 64f;
        batch.draw(texture, position.x - size / 2f, position.y - size / 2f, size, size);
    }

    public void renderRange(SpriteBatch batch) {
        // Range rendering intentionally omitted for clarity to keep visuals tidy.
    }

    public TowerType getType() {
        return type;
    }

    public float getRangeSquared() {
        float range = getRange();
        return range * range;
    }

    public float getRange() {
        return type.getRange();
    }

    public float getDamage() {
        return type.getDamage() + damageLevel * type.getDamageUpgradeBonus();
    }

    public float getFireRate() {
        return type.getFireRate() + speedLevel * type.getSpeedUpgradeBonus();
    }

    public boolean upgrade(TowerUpgradeType upgradeType) {
        if (upgradeType == TowerUpgradeType.DAMAGE) {
            if (damageLevel >= TowerUpgradeType.MAX_LEVEL) {
                return false;
            }
            damageLevel += 1;
            return true;
        }
        if (speedLevel >= TowerUpgradeType.MAX_LEVEL) {
            return false;
        }
        speedLevel += 1;
        return true;
    }

    public int getUpgradeCost(TowerUpgradeType upgradeType) {
        int level = upgradeType == TowerUpgradeType.DAMAGE ? damageLevel : speedLevel;
        int baseCost = upgradeType == TowerUpgradeType.DAMAGE ? type.getDamageUpgradeCost() : type.getSpeedUpgradeCost();
        return Math.round(baseCost * (1f + level * 0.35f));
    }

    public int getUpgradeLevel(TowerUpgradeType upgradeType) {
        return upgradeType == TowerUpgradeType.DAMAGE ? damageLevel : speedLevel;
    }

    public String getTargetModeLabel() {
        return targetMode.getLabel();
    }

    public void cycleTargetMode() {
        modeIndex = (modeIndex + 1) % MODES.length;
        targetMode = MODES[modeIndex];
    }

    private enum TargetMode {
        NEAREST("Nearest") {
            @Override
            Enemy selectTarget(List<Enemy> enemies, Vector2 towerPos, float rangeSquared) {
                Enemy closest = null;
                float bestDistance = Float.MAX_VALUE;
                for (Enemy enemy : enemies) {
                    if (enemy.isDead()) {
                        continue;
                    }
                    float dst2 = enemy.getPosition().dst2(towerPos);
                    if (dst2 <= rangeSquared && dst2 < bestDistance) {
                        bestDistance = dst2;
                        closest = enemy;
                    }
                }
                return closest;
            }
        },
        FIRST("First") {
            @Override
            Enemy selectTarget(List<Enemy> enemies, Vector2 towerPos, float rangeSquared) {
                Enemy furthest = null;
                float maxProgress = -1f;
                for (Enemy enemy : enemies) {
                    if (enemy.isDead()) {
                        continue;
                    }
                    float dst2 = enemy.getPosition().dst2(towerPos);
                    if (dst2 <= rangeSquared && enemy.getProgress() > maxProgress) {
                        maxProgress = enemy.getProgress();
                        furthest = enemy;
                    }
                }
                return furthest;
            }
        },
        STRONGEST("Strongest") {
            @Override
            Enemy selectTarget(List<Enemy> enemies, Vector2 towerPos, float rangeSquared) {
                Enemy strongest = null;
                float highestHealth = -1f;
                for (Enemy enemy : enemies) {
                    if (enemy.isDead()) {
                        continue;
                    }
                    float dst2 = enemy.getPosition().dst2(towerPos);
                    if (dst2 <= rangeSquared && enemy.getHealth() > highestHealth) {
                        strongest = enemy;
                        highestHealth = enemy.getHealth();
                    }
                }
                return strongest;
            }
        };

        private final String label;

        TargetMode(String label) {
            this.label = label;
        }

        abstract Enemy selectTarget(List<Enemy> enemies, Vector2 towerPos, float rangeSquared);

        String getLabel() {
            return label;
        }
    }
}
