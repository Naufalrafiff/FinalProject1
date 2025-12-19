package com.groupf.towerdefense.observer;

/**
 * Observers implement this to receive high-level game events.
 */
public interface GameObserver {
    void onNotify(GameEvent event);
}
