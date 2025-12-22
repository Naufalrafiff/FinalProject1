package com.groupf.towerdefense.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.groupf.towerdefense.assets.GameAssetManager;

public class Projectile extends GameObject {
    private final Texture texture;
    private final Vector2 velocity = new Vector2();
    private Enemy target;
    private float speed;
    private float damage;
    private boolean active;

    public Projectile() {
        super(0f, 0f);
        this.texture = GameAssetManager.getInstance().getTexture("raul.png");
    }

    public void init(Vector2 origin, Enemy target, float speed, float damage) {
        this.position.set(origin);
        this.target = target;
        this.speed = speed;
        this.damage = damage;
        this.active = true;
        if (target != null) {
            velocity.set(target.getPosition()).sub(position).nor().scl(speed);
        } else {
            active = false;
        }
    }

    @Override
    public void update(float delta) {
        if (!active || target == null || target.isDead()) {
            active = false;
            return;
        }

        position.mulAdd(velocity, delta);
        if (position.dst2(target.getPosition()) <= 140f) {
            target.takeDamage(damage);
            active = false;
        }
    }

    @Override
    public void render(SpriteBatch batch) {
        if (!active) {
            return;
        }
        float size = 16f;
        batch.draw(texture, position.x - size / 2f, position.y - size / 2f, size, size);
    }

    public boolean isActive() {
        return active;
    }

    public void deactivate() {
        active = false;
    }
}
