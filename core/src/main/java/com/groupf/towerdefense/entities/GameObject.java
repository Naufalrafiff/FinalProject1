package com.groupf.towerdefense.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;

public abstract class GameObject {
    protected final Vector2 position = new Vector2();

    protected GameObject(float x, float y) {
        this.position.set(x, y);
    }

    public Vector2 getPosition() {
        return position;
    }

    public abstract void update(float delta);

    public abstract void render(SpriteBatch batch);
}
