package com.campuscare.model;

import java.util.ArrayList;
import java.util.List;

import com.campuscare.observer.IncidentObserver;
import com.campuscare.observer.IncidentSubject;

/** Incident entity and the Subject in the Observer pattern. */
public class Incident implements IncidentSubject {

    private final List<IncidentObserver> observers = new ArrayList<>();

    private String id;
    private String title;
    private String description;
    private IncidentCategory category;
    private String location;
    private IncidentPriority priority;
    private String reportedBy;
    private String notificationMethod;
    private String reportedAt;
    private IncidentStatus status = IncidentStatus.REPORTED;
    private String lastUpdateMessage = "";

    public List<String> validate() {
        List<String> errors = new ArrayList<>();
        if (isBlank(title)) {
            errors.add("Title is required.");
        }
        if (isBlank(location)) {
            errors.add("Location is required.");
        }
        if (isBlank(description)) {
            errors.add("Description is required.");
        }
        if (category == null) {
            errors.add("Category is required.");
        }
        return errors;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public IncidentCategory getCategory() {
        return category;
    }

    public void setCategory(IncidentCategory category) {
        this.category = category;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public IncidentPriority getPriority() {
        return priority;
    }

    public void setPriority(IncidentPriority priority) {
        this.priority = priority;
    }

    public String getReportedBy() {
        return reportedBy;
    }

    public void setReportedBy(String reportedBy) {
        this.reportedBy = reportedBy;
    }

    public String getNotificationMethod() {
        return notificationMethod;
    }

    public void setNotificationMethod(String notificationMethod) {
        this.notificationMethod = notificationMethod;
    }

    public String getReportedAt() {
        return reportedAt;
    }

    public void setReportedAt(String reportedAt) {
        this.reportedAt = reportedAt;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    @Override
    public void subscribe(IncidentObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void unsubscribe(IncidentObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers() {
        for (IncidentObserver observer : List.copyOf(observers)) {
            observer.update(this, lastUpdateMessage);
        }
    }

    /** Restores a status from storage without firing observer transitions. */
    public void setStatusSilently(IncidentStatus loaded) {
        status = loaded;
    }

    /** Status may only advance one step at a time; repeats and skips are rejected. */
    public void setStatus(IncidentStatus next) {
        if (next == null || next.ordinal() != status.ordinal() + 1) {
            throw new IllegalArgumentException(
                    "Cannot change status from " + status + " to " + next);
        }
        lastUpdateMessage = status.displayName() + " → " + next.displayName();
        status = next;
        notifyObservers();
    }

    public String getLastUpdateMessage() {
        return lastUpdateMessage;
    }

    public void setLastUpdateMessage(String lastUpdateMessage) {
        this.lastUpdateMessage = lastUpdateMessage;
    }
}
