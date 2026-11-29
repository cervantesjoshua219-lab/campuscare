package com.campuscare.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.campuscare.database.DatabaseManager;
import com.campuscare.model.Incident;
import com.campuscare.model.IncidentCategory;
import com.campuscare.model.IncidentPriority;
import com.campuscare.model.IncidentStatus;
import com.campuscare.model.Subscriber;
import com.campuscare.repository.ActivityRepository;
import com.campuscare.repository.IncidentRepository;
import com.campuscare.repository.SqliteNotificationRepository;
import com.campuscare.repository.SubscriberRepository;

class IncidentServiceStatusTest {

    @TempDir
    Path tempDir;

    @Test
    void statusChangeNotifiesOnlySubscribedObservers() throws Exception {
        DatabaseManager db = new DatabaseManager(tempDir.resolve("service.db").toString());
        db.initialize();
        IncidentRepository incidents = new IncidentRepository(db);
        SubscriberRepository subscribers = new SubscriberRepository(db);
        SqliteNotificationRepository notifications = new SqliteNotificationRepository(db);
        ActivityRepository activities = new ActivityRepository(db);

        Incident incident = new Incident();
        incident.setId("INC-1001");
        incident.setTitle("Lab PC down");
        incident.setDescription("Station 4 will not boot.");
        incident.setCategory(IncidentCategory.LABORATORY);
        incident.setLocation("Lab 1");
        incident.setPriority(IncidentPriority.HIGH);
        incident.setReportedBy("Admin");
        incident.setNotificationMethod("Email");
        incidents.insert(incident);

        Subscriber lab = subscriber("SUB-1", "Laboratory Technician");
        Subscriber it = subscriber("SUB-2", "IT Support Staff");
        subscribers.insert(lab);
        subscribers.insert(it);
        subscribers.subscribe("INC-1001", lab.getId());
        subscribers.subscribe("INC-1001", it.getId());

        IncidentService service = new IncidentService(incidents, subscribers, notifications, activities);
        Incident loaded = service.findById("INC-1001");
        subscribers.unsubscribe("INC-1001", lab.getId());

        List<String> notified = service.changeStatus(loaded, IncidentStatus.IN_PROGRESS);

        assertEquals(List.of("IT Support Staff"), notified);
        assertEquals(1, notifications.findAll().size());
        assertEquals("IT Support Staff", notifications.findAll().get(0).getRecipient());
        assertEquals("Reported → In Progress", notifications.findAll().get(0).getMessage());
        assertEquals(1, activities.findByIncident("INC-1001").size());
        assertFalse(notified.contains("Laboratory Technician"));

        service.changeStatus(loaded, IncidentStatus.RESOLVED);
        assertEquals(2, notifications.findAll().size());
        assertTrue(loaded.getStatus() == IncidentStatus.RESOLVED);

        DatabaseManager reopened = new DatabaseManager(tempDir.resolve("service.db").toString());
        reopened.initialize();
        Incident persisted = new IncidentRepository(reopened).findById("INC-1001").orElseThrow();
        assertEquals(IncidentStatus.RESOLVED, persisted.getStatus());
    }

    private Subscriber subscriber(String id, String name) {
        Subscriber subscriber = new Subscriber();
        subscriber.setId(id);
        subscriber.setName(name);
        subscriber.setRole(name);
        subscriber.setEmail(name + "@campus.edu");
        subscriber.setPhone("555-0100");
        subscriber.setDepartment("Lab");
        return subscriber;
    }
}
