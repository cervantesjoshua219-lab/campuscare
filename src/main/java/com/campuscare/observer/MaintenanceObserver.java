package com.campuscare.observer;

import com.campuscare.model.Subscriber;

/** Concrete observer: Maintenance Staff. */
public class MaintenanceObserver extends AbstractIncidentObserver {

    public MaintenanceObserver(Subscriber subscriber) {
        super(subscriber);
    }

    @Override
    public String deliveryMethod() {
        return "In-App";
    }
}
