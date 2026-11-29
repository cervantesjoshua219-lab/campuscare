package com.campuscare.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.campuscare.model.ActivityLog;
import com.campuscare.model.Incident;
import com.campuscare.model.IncidentStatus;
import com.campuscare.model.NotificationRecord;
import com.campuscare.model.Subscriber;
import com.campuscare.observer.AbstractIncidentObserver;
import com.campuscare.observer.ObserverFactory;
import com.campuscare.repository.ActivityRepository;
import com.campuscare.repository.IncidentRepository;
import com.campuscare.repository.NotificationRepository;
import com.campuscare.repository.SubscriberRepository;
import com.campuscare.util.DateUtils;

/** Coordinates persistence with the Observer pattern for status changes. */
public class IncidentService {

    private final IncidentRepository incidents;
    private final SubscriberRepository subscribers;
    private final NotificationRepository notifications;
    private final ActivityRepository activities;
    private final Map<String, List<AbstractIncidentObserver>> attached = new HashMap<>();

    public IncidentService(IncidentRepository incidents, SubscriberRepository subscribers,
                           NotificationRepository notifications, ActivityRepository activities) {
        this.incidents = incidents;
        this.subscribers = subscribers;
        this.notifications = notifications;
        this.activities = activities;
    }

    public List<Incident> findAll() {
        return incidents.findAll();
    }

    public List<Incident> search(String text, String category, String priority, String status) {
        return incidents.search(text, category, priority, status);
    }

    public Incident findById(String id) {
        return incidents.findById(id).orElseThrow(() -> new IllegalArgumentException("Unknown incident: " + id));
    }

    public Incident create(Incident incident) {
        List<String> errors = incident.validate();
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join(" ", errors));
        }
        if (incident.getId() == null || incident.getId().isBlank()) {
            incident.setId(incidents.nextId());
        }
        incident.setReportedAt(DateUtils.now());
        incident.setStatusSilently(IncidentStatus.REPORTED);
        incidents.insert(incident);
        log(incident.getId(), "Incident reported", "Reported by " + incident.getReportedBy());
        return incident;
    }

    public void update(Incident incident) {
        List<String> errors = incident.validate();
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join(" ", errors));
        }
        incidents.update(incident);
        log(incident.getId(), "Incident updated", "Details edited");
    }

    public void delete(String id) {
        incidents.delete(id);
        attached.remove(id);
    }

    public void subscribeAll(Incident incident) {
        for (Subscriber subscriber : subscribers.findAll()) {
            subscribe(incident, subscriber);
        }
    }

    public void subscribe(Incident incident, Subscriber subscriber) {
        subscribers.subscribe(incident.getId(), subscriber.getId());
        List<AbstractIncidentObserver> observers = attached.computeIfAbsent(incident.getId(), key -> new ArrayList<>());
        boolean present = observers.stream()
                .anyMatch(o -> o.getSubscriber().getId().equals(subscriber.getId()));
        if (!present) {
            AbstractIncidentObserver observer = ObserverFactory.create(subscriber);
            observers.add(observer);
            incident.subscribe(observer);
        }
    }

    public void unsubscribe(Incident incident, Subscriber subscriber) {
        subscribers.unsubscribe(incident.getId(), subscriber.getId());
        List<AbstractIncidentObserver> observers = attached.get(incident.getId());
        if (observers != null) {
            observers.removeIf(o -> {
                if (o.getSubscriber().getId().equals(subscriber.getId())) {
                    incident.unsubscribe(o);
                    return true;
                }
                return false;
            });
        }
    }

    public boolean isSubscribed(String incidentId, String subscriberId) {
        return subscribers.isSubscribed(incidentId, subscriberId);
    }

    public List<Subscriber> subscribersFor(String incidentId) {
        return subscribers.findByIncident(incidentId);
    }

    /** Applies the status transition and returns the display names actually notified. */
    public List<String> changeStatus(Incident incident, IncidentStatus next) {
        attachCurrentObservers(incident);
        incident.setStatus(next);
        incidents.update(incident);

        List<String> notified = new ArrayList<>();
        for (AbstractIncidentObserver observer : attached.getOrDefault(incident.getId(), List.of())) {
            notified.add(observer.displayName());
            NotificationRecord record = new NotificationRecord();
            record.setIncidentId(incident.getId());
            record.setIncidentTitle(incident.getTitle());
            record.setMethod(observer.deliveryMethod());
            record.setRecipient(observer.displayName());
            record.setMessage(incident.getLastUpdateMessage());
            record.setCreatedAt(DateUtils.now());
            record.setDeliveryStatus("Simulated");
            notifications.insert(record);
        }
        log(incident.getId(), "Status changed", incident.getLastUpdateMessage());
        return notified;
    }

    private void attachCurrentObservers(Incident incident) {
        List<AbstractIncidentObserver> observers = new ArrayList<>();
        for (Subscriber subscriber : subscribers.findByIncident(incident.getId())) {
            AbstractIncidentObserver observer = ObserverFactory.create(subscriber);
            observers.add(observer);
            incident.subscribe(observer);
        }
        attached.put(incident.getId(), observers);
    }

    private void log(String incidentId, String event, String details) {
        ActivityLog log = new ActivityLog();
        log.setIncidentId(incidentId);
        log.setEvent(event);
        log.setDetails(details);
        log.setCreatedAt(DateUtils.now());
        activities.insert(log);
    }
}
