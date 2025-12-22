package com.groupf.towerdefense.observer;

/**
 * Enumerates high-level events that UI and other systems can react to.
 */
public enum GameEventType {
    SCORE_CHANGED,
    LIVES_CHANGED,
    WAVE_STARTED,
    WAVE_COMPLETED,
    STATE_CHANGED,
    MODE_SELECTED,
    CURRENCY_CHANGED,
    TOWER_PLACED,
    TOWER_UPGRADED
}
