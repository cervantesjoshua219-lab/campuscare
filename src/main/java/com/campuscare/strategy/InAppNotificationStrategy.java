package com.campuscare.strategy;

import com.campuscare.model.Incident;

/** Concrete strategy: simulated in-app delivery. */
public class InAppNotificationStrategy implements NotificationStrategy {

    @Override
    public void sendNotification(Incident incident, String message) {
        System.out.printf("[In-App] To: %s | Incident: %s (%s)%n  %s%n",
                incident.getReportedBy(), incident.getId(), incident.getTitle(), message);
    }

    @Override
    public String methodName() {
        return "In-App";
    }
}
