package com.groupf.towerdefense.observer;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Immutable event payload dispatched through the observer system.
 */
public final class GameEvent {
    private final GameEventType type;
    private final Map<String, Object> payload;

    public GameEvent(GameEventType type, Map<String, Object> payload) {
        this.type = type;
        this.payload = payload == null ? Collections.emptyMap() : Collections.unmodifiableMap(new HashMap<>(payload));
    }

    public GameEventType getType() {
        return type;
    }

    public Map<String, Object> getPayload() {
        return payload;
    }
}
