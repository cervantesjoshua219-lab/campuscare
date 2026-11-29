package com.campuscare.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.campuscare.database.DatabaseManager;
import com.campuscare.repository.IncidentRepository;
import com.campuscare.repository.SubscriberRepository;

class SeedDataTest {

    @TempDir
    Path tempDir;

    @Test
    void seedsOnlyOnceAndSubscribesAllThreeObservers() throws Exception {
        DatabaseManager db = new DatabaseManager(tempDir.resolve("seed.db").toString());
        db.initialize();
        SeedData.seedIfEmpty(db);
        SeedData.seedIfEmpty(db);

        IncidentRepository incidents = new IncidentRepository(db);
        SubscriberRepository subscribers = new SubscriberRepository(db);
        assertEquals(3, incidents.findAll().size());
        assertEquals(3, subscribers.count());
        assertEquals(3, subscribers.findByIncident("INC-1001").size());
    }

    @Test
    void doesNotReseedSubscribersWhenOnlyIncidentsWereDeleted() throws Exception {
        DatabaseManager db = new DatabaseManager(tempDir.resolve("seed2.db").toString());
        db.initialize();
        SeedData.seedIfEmpty(db);
        new IncidentRepository(db).findAll().forEach(i ->
                db.update("DELETE FROM incidents WHERE id = ?", i.getId()));

        SeedData.seedIfEmpty(db);

        assertEquals(0, new IncidentRepository(db).findAll().size());
        assertEquals(3, new SubscriberRepository(db).count());
    }
}
