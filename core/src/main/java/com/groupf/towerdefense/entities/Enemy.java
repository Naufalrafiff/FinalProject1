package com.groupf.towerdefense.entities;

import java.util.List;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.groupf.towerdefense.assets.GameAssetManager;

public class Enemy extends GameObject {
    private final Texture texture;
    private final List<Vector2> path;
    private final Vector2 velocity = new Vector2();
    private final float baseSpeed;
    private int currentWaypoint = 0;
    private float health;
    private final float maxHealth;
    private boolean reachedGoal;
    private float progress;

    public Enemy(List<Vector2> path, float speed, float health) {
        super(path.get(0).x, path.get(0).y);
        this.path = path;
        this.health = health;
        this.maxHealth = health;
        this.texture = GameAssetManager.getInstance().getTexture("raul.png");
        this.baseSpeed = speed;
        advanceToNextWaypoint();
    }

    private void advanceToNextWaypoint() {
        if (currentWaypoint >= path.size() - 1) {
            velocity.setZero();
            return;
        }
        Vector2 destination = path.get(currentWaypoint + 1);
        velocity.set(destination).sub(position).nor().scl(baseSpeed);
    }

    @Override
    public void update(float delta) {
        if (isDead() || velocity.isZero()) {
            return;
        }

        position.mulAdd(velocity, delta);
        Vector2 destination = currentWaypoint + 1 < path.size() ? path.get(currentWaypoint + 1) : path.get(currentWaypoint);
        if (position.dst2(destination) <= 16f) {
            currentWaypoint++;
            progress = Math.min(1f, currentWaypoint / (float) (path.size() - 1));
            if (currentWaypoint >= path.size() - 1) {
                velocity.setZero();
                reachedGoal = true;
                progress = 1f;
            } else {
                advanceToNextWaypoint();
            }
        }
    }

    @Override
    public void render(SpriteBatch batch) {
        float size = 48f;
        batch.draw(texture, position.x - size / 2f, position.y - size / 2f, size, size);
    }

    public void takeDamage(float damage) {
        health -= damage;
    }

    public boolean isDead() {
        return health <= 0f;
    }

    public float getProgress() {
        return progress;
    }

    public float getHealth() {
        return health;
    }

    public float getMaxHealth() {
        return maxHealth;
    }

    public boolean hasReachedGoal() {
        return reachedGoal;
    }
}
