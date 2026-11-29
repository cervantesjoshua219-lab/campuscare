package com.campuscare.service;

import com.campuscare.database.DatabaseManager;
import com.campuscare.model.Incident;
import com.campuscare.model.IncidentCategory;
import com.campuscare.model.IncidentPriority;
import com.campuscare.model.IncidentStatus;
import com.campuscare.model.Subscriber;
import com.campuscare.repository.IncidentRepository;
import com.campuscare.repository.SubscriberRepository;

/** Seeds a demo dataset only when the database is completely empty. */
public final class SeedData {

    private SeedData() {
    }

    public static void seedIfEmpty(DatabaseManager db) {
        IncidentRepository incidents = new IncidentRepository(db);
        SubscriberRepository existingSubscribers = new SubscriberRepository(db);
        if (!incidents.findAll().isEmpty() || existingSubscribers.count() > 0) {
            return;
        }

        incidents.insert(sample("INC-1001", "Laboratory Computer Malfunction",
                "Computer Laboratory 1", "Computer in station 4 fails to boot.",
                IncidentCategory.LABORATORY, IncidentPriority.HIGH, IncidentStatus.IN_PROGRESS,
                "Prof. Ada", "Email", "2026-11-28 09:15:00"));
        incidents.insert(sample("INC-1002", "Wi-Fi Connectivity Issue",
                "Library", "Students report intermittent Wi-Fi disconnections.",
                IncidentCategory.IT, IncidentPriority.MEDIUM, IncidentStatus.REPORTED,
                "Prof. Ada", "SMS", "2026-11-29 11:40:00"));
        incidents.insert(sample("INC-1003", "Classroom Projector Failure",
                "Room 204", "Projector does not power on after being connected.",
                IncidentCategory.CLASSROOM_MAINTENANCE, IncidentPriority.LOW, IncidentStatus.RESOLVED,
                "Admin", "In-App", "2026-11-30 08:05:00"));

        SubscriberRepository subscribers = new SubscriberRepository(db);
        Subscriber labTech = subscriber("SUB-001", "Laboratory Technician", "Laboratory Technician",
                "labtech@campus.edu", "555-0101", "Laboratory");
        Subscriber itSupport = subscriber("SUB-002", "IT Support Staff", "IT Support Staff",
                "itsupport@campus.edu", "555-0102", "IT Services");
        Subscriber coordinator = subscriber("SUB-003", "Department Coordinator", "Department Coordinator",
                "coordinator@campus.edu", "555-0103", "Academic Affairs");
        subscribers.insert(labTech);
        subscribers.insert(itSupport);
        subscribers.insert(coordinator);

        subscribers.subscribe("INC-1001", labTech.getId());
        subscribers.subscribe("INC-1001", itSupport.getId());
        subscribers.subscribe("INC-1001", coordinator.getId());
    }

    private static Incident sample(String id, String title, String location, String description,
                                   IncidentCategory category, IncidentPriority priority, IncidentStatus status,
                                   String reportedBy, String method, String reportedAt) {
        Incident incident = new Incident();
        incident.setId(id);
        incident.setTitle(title);
        incident.setLocation(location);
        incident.setDescription(description);
        incident.setCategory(category);
        incident.setPriority(priority);
        incident.setStatusSilently(status);
        incident.setReportedBy(reportedBy);
        incident.setNotificationMethod(method);
        incident.setReportedAt(reportedAt);
        return incident;
    }

    private static Subscriber subscriber(String id, String name, String role, String email,
                                         String phone, String department) {
        Subscriber subscriber = new Subscriber();
        subscriber.setId(id);
        subscriber.setName(name);
        subscriber.setRole(role);
        subscriber.setEmail(email);
        subscriber.setPhone(phone);
        subscriber.setDepartment(department);
        return subscriber;
    }
}
