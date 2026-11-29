package com.campuscare.observer;

import com.campuscare.model.Incident;

/** Observer interface in the Observer pattern. */
public interface IncidentObserver {
    void update(Incident incident, String message);

    String displayName();

    String deliveryMethod();
}
