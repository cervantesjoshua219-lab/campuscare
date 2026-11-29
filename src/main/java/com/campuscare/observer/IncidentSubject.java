package com.campuscare.observer;

/** Subject interface in the Observer pattern. */
public interface IncidentSubject {
    void subscribe(IncidentObserver observer);

    void unsubscribe(IncidentObserver observer);

    void notifyObservers();
}
