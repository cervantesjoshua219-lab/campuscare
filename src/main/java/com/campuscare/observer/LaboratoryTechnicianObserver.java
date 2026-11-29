package com.campuscare.observer;

import com.campuscare.model.Subscriber;

/** Concrete observer: Laboratory Technician. */
public class LaboratoryTechnicianObserver extends AbstractIncidentObserver {

    public LaboratoryTechnicianObserver(Subscriber subscriber) {
        super(subscriber);
    }

    @Override
    public String deliveryMethod() {
        return "In-App";
    }
}
