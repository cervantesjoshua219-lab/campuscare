package com.campuscare.strategy;

import com.campuscare.model.Incident;

/** Strategy interface: selects how a notification is simulated. */
public interface NotificationStrategy {
    void sendNotification(Incident incident, String message);

    String methodName();
}
