package com.campuscare.observer;

import com.campuscare.model.Subscriber;

/** Concrete observer: Campus Security. */
public class CampusSecurityObserver extends AbstractIncidentObserver {

    public CampusSecurityObserver(Subscriber subscriber) {
        super(subscriber);
    }

    @Override
    public String deliveryMethod() {
        return "SMS";
    }
}
