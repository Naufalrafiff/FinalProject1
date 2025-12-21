package com.groupf.towerdefense.pool;

import java.util.ArrayDeque;
import java.util.Deque;

import com.groupf.towerdefense.entities.Projectile;

public class ProjectilePool {
    private final Deque<Projectile> freeProjectiles = new ArrayDeque<>();

    public ProjectilePool(int initialCapacity) {
        for (int i = 0; i < initialCapacity; i++) {
            freeProjectiles.push(new Projectile());
        }
    }

    public Projectile obtain() {
        return freeProjectiles.isEmpty() ? new Projectile() : freeProjectiles.pop();
    }

    public void free(Projectile projectile) {
        projectile.deactivate();
        freeProjectiles.push(projectile);
    }
}
