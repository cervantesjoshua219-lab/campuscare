package com.campuscare.strategy;

import com.campuscare.model.Incident;

/** Concrete strategy: simulated email delivery. */
public class EmailNotificationStrategy implements NotificationStrategy {

    @Override
    public void sendNotification(Incident incident, String message) {
        System.out.printf("[Email] To: %s | Incident: %s (%s)%n  %s%n",
                incident.getReportedBy(), incident.getId(), incident.getTitle(), message);
    }

    @Override
    public String methodName() {
        return "Email";
    }
}
