package com.plactions.patterns.behavioral;

public interface GameSubject {
    void attach(GameObserver observer);
    void detach(GameObserver observer);
    void notifyObservers(GameEvent event);
}