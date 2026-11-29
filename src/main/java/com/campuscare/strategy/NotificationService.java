package com.campuscare.strategy;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import com.campuscare.model.Incident;
import com.campuscare.model.NotificationRecord;
import com.campuscare.repository.NotificationRepository;

/** Context for the Strategy pattern; owns strategy selection and history recording. */
public class NotificationService {

    private final NotificationRepository repository;
    private final Map<String, NotificationStrategy> strategies = new HashMap<>();
    private NotificationStrategy active;

    public NotificationService(NotificationRepository repository) {
        this.repository = repository;
        register(new EmailNotificationStrategy());
        register(new SMSNotificationStrategy());
        register(new InAppNotificationStrategy());
        this.active = strategies.get("Email");
    }

    private void register(NotificationStrategy strategy) {
        strategies.put(strategy.methodName(), strategy);
    }

    public void setStrategy(NotificationStrategy strategy) {
        this.active = strategy;
    }

    public void setStrategyFor(String method) {
        NotificationStrategy selected = strategies.get(method);
        if (selected == null) {
            throw new IllegalArgumentException("Unknown notification method: " + method);
        }
        this.active = selected;
    }

    public NotificationStrategy activeStrategy() {
        return active;
    }

    public void notify(Incident incident, String message) {
        active.sendNotification(incident, message);

        NotificationRecord record = new NotificationRecord();
        record.setIncidentId(incident.getId());
        record.setIncidentTitle(incident.getTitle());
        record.setMethod(active.methodName());
        record.setRecipient(incident.getReportedBy());
        record.setMessage(message);
        record.setCreatedAt(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        record.setDeliveryStatus("Simulated");
        repository.insert(record);
    }
}
