package com.campuscare.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DatabaseManagerTest {

    @TempDir
    Path tempDir;

    @Test
    void createsAllFiveTablesAndEnablesForeignKeys() throws Exception {
        DatabaseManager db = new DatabaseManager(tempDir.resolve("campuscare-test.db").toString());
        db.initialize();

        Set<String> tables = new HashSet<>();
        try (Connection connection = db.connection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT name FROM sqlite_master WHERE type='table'")) {
            while (result.next()) {
                tables.add(result.getString(1));
            }
        }
        assertTrue(tables.containsAll(Set.of(
                "incidents", "subscribers", "incident_subscriptions", "notifications", "activity_logs")),
                "missing tables: " + tables);

        try (Connection connection = db.connection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("PRAGMA foreign_keys")) {
            assertTrue(result.next());
            assertEquals(1, result.getInt(1));
        }
    }
}
