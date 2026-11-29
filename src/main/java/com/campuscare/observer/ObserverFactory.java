package com.campuscare.observer;

import com.campuscare.model.Subscriber;

/** Creates the concrete observer matching a subscriber's role. */
public final class ObserverFactory {

    private ObserverFactory() {
    }

    public static AbstractIncidentObserver create(Subscriber subscriber) {
        String role = subscriber.getRole() == null ? "" : subscriber.getRole().trim();
        return switch (role) {
            case "Laboratory Technician" -> new LaboratoryTechnicianObserver(subscriber);
            case "IT Support Staff" -> new ITSupportObserver(subscriber);
            case "Department Coordinator" -> new DepartmentCoordinatorObserver(subscriber);
            case "Campus Security" -> new CampusSecurityObserver(subscriber);
            case "Maintenance Staff" -> new MaintenanceObserver(subscriber);
            default -> new DepartmentCoordinatorObserver(subscriber);
        };
    }
}
