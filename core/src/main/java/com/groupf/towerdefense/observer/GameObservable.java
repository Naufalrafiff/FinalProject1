package com.groupf.towerdefense.observer;

public interface GameObservable {
    void addObserver(GameObserver observer);

    void removeObserver(GameObserver observer);

    void notifyObservers(GameEvent event);
}
