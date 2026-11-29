package com.campuscare.observer;

import java.util.ArrayList;
import java.util.List;

import com.campuscare.model.Incident;
import com.campuscare.model.Subscriber;

/** Shared observer behavior; concrete observers only set their delivery method. */
public abstract class AbstractIncidentObserver implements IncidentObserver {

    private final Subscriber subscriber;
    private final List<String> updates = new ArrayList<>();

    protected AbstractIncidentObserver(Subscriber subscriber) {
        this.subscriber = subscriber;
    }

    @Override
    public void update(Incident incident, String message) {
        updates.add(message);
        System.out.printf("[%s] %s received update for %s: %s%n",
                deliveryMethod(), displayName(), incident.getId(), message);
    }

    public List<String> updates() {
        return List.copyOf(updates);
    }

    public Subscriber getSubscriber() {
        return subscriber;
    }

    @Override
    public String displayName() {
        return subscriber.getName();
    }
}
