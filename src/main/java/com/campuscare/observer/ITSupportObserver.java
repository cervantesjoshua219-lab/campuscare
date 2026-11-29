package com.campuscare.observer;

import com.campuscare.model.Subscriber;

/** Concrete observer: IT Support Staff. */
public class ITSupportObserver extends AbstractIncidentObserver {

    public ITSupportObserver(Subscriber subscriber) {
        super(subscriber);
    }

    @Override
    public String deliveryMethod() {
        return "SMS";
    }
}
