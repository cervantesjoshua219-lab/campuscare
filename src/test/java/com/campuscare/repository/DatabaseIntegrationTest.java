package com.campuscare.repository;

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
import com.campuscare.model.NotificationRecord;
import com.campuscare.model.Subscriber;

class DatabaseIntegrationTest {

    @TempDir
    Path tempDir;

    private DatabaseManager db() throws Exception {
        DatabaseManager db = new DatabaseManager(tempDir.resolve("integration.db").toString());
        db.initialize();
        return db;
    }

    private Incident incident(String id, String title, IncidentStatus status) {
        Incident incident = new Incident();
        incident.setId(id);
        incident.setTitle(title);
        incident.setDescription("Description for " + title);
        incident.setCategory(IncidentCategory.IT);
        incident.setLocation("Library");
        incident.setPriority(IncidentPriority.HIGH);
        incident.setReportedBy("Admin");
        incident.setNotificationMethod("Email");
        incident.setReportedAt("2026-11-30 10:00:00");
        incident.setStatusSilently(status);
        return incident;
    }

    private Subscriber subscriber(String id, String name) {
        Subscriber subscriber = new Subscriber();
        subscriber.setId(id);
        subscriber.setName(name);
        subscriber.setRole("IT Support Staff");
        subscriber.setEmail(name + "@campus.edu");
        subscriber.setPhone("555-0100");
        subscriber.setDepartment("IT");
        return subscriber;
    }

    private NotificationRecord notification(String title) {
        NotificationRecord record = new NotificationRecord();
        record.setIncidentId("INC-1001");
        record.setIncidentTitle(title);
        record.setMethod("Email");
        record.setRecipient("Admin");
        record.setMessage("Test notification");
        record.setCreatedAt("2026-11-30 10:00:00");
        record.setDeliveryStatus("Simulated");
        return record;
    }

    @Test
    void reopenedDatabaseKeepsIncident() throws Exception {
        IncidentRepository repository = new IncidentRepository(db());
        repository.insert(incident("INC-1001", "Persistent incident", IncidentStatus.REPORTED));

        DatabaseManager reopened = new DatabaseManager(tempDir.resolve("integration.db").toString());
        reopened.initialize();
        Incident found = new IncidentRepository(reopened).findById("INC-1001").orElseThrow();

        assertEquals("Persistent incident", found.getTitle());
        assertEquals(IncidentStatus.REPORTED, found.getStatus());
    }

    @Test
    void searchHandlesSqlWildcards() throws Exception {
        DatabaseManager db = db();
        new IncidentRepository(db).insert(incident("INC-1001", "50% \"special\"", IncidentStatus.REPORTED));
        SqliteNotificationRepository notifications = new SqliteNotificationRepository(db);
        notifications.insert(notification("50% \"special\""));

        assertEquals(1, notifications.search("50%", "", "").size());
        assertTrue(notifications.search("nomatch", "", "").isEmpty());
    }

    @Test
    void statusCountsTrackChanges() throws Exception {
        DatabaseManager db = db();
        IncidentRepository incidents = new IncidentRepository(db);
        incidents.insert(incident("INC-1001", "One", IncidentStatus.REPORTED));
        incidents.insert(incident("INC-1002", "Two", IncidentStatus.RESOLVED));

        assertEquals(1, incidents.statusCounts().get(IncidentStatus.REPORTED));
        assertEquals(1, incidents.statusCounts().get(IncidentStatus.RESOLVED));
    }

    @Test
    void subscribeAndUnsubscribeArePersisted() throws Exception {
        DatabaseManager db = db();
        IncidentRepository incidents = new IncidentRepository(db);
        incidents.insert(incident("INC-1001", "One", IncidentStatus.REPORTED));
        SubscriberRepository subscribers = new SubscriberRepository(db);
        subscribers.insert(subscriber("SUB-1", "Lab Tech"));

        assertFalse(subscribers.isSubscribed("INC-1001", "SUB-1"));
        subscribers.subscribe("INC-1001", "SUB-1");
        assertTrue(subscribers.isSubscribed("INC-1001", "SUB-1"));
        assertEquals(1, subscribers.findByIncident("INC-1001").size());

        subscribers.unsubscribe("INC-1001", "SUB-1");
        assertFalse(subscribers.isSubscribed("INC-1001", "SUB-1"));
    }

    @Test
    void unreadCountAndMarkAllRead() throws Exception {
        DatabaseManager db = db();
        new IncidentRepository(db).insert(incident("INC-1001", "One", IncidentStatus.REPORTED));
        SqliteNotificationRepository notifications = new SqliteNotificationRepository(db);
        notifications.insert(notification("One"));
        notifications.insert(notification("Two"));

        assertEquals(2, notifications.unreadCount());
        notifications.markAllRead();
        assertEquals(0, notifications.unreadCount());
        List<NotificationRecord> all = notifications.findAll();
        assertTrue(all.stream().allMatch(NotificationRecord::isRead));
    }
}
