package com.campuscare.observer;

import com.campuscare.model.Subscriber;

/** Concrete observer: Department Coordinator. */
public class DepartmentCoordinatorObserver extends AbstractIncidentObserver {

    public DepartmentCoordinatorObserver(Subscriber subscriber) {
        super(subscriber);
    }

    @Override
    public String deliveryMethod() {
        return "Email";
    }
}
