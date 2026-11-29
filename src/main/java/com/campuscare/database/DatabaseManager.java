package com.campuscare.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Owns the SQLite connection lifecycle and schema creation. */
public class DatabaseManager {

    @FunctionalInterface
    public interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    private final String dbPath;

    public DatabaseManager(String dbPath) {
        this.dbPath = dbPath;
    }

    public Connection connection() throws SQLException {
        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }
        return connection;
    }

    public void initialize() throws SQLException {
        try (Connection connection = connection()) {
            connection.setAutoCommit(false);
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate("""
                        CREATE TABLE IF NOT EXISTS incidents (
                            id TEXT PRIMARY KEY,
                            title TEXT NOT NULL,
                            description TEXT,
                            category TEXT NOT NULL,
                            location TEXT NOT NULL,
                            priority TEXT NOT NULL,
                            reported_by TEXT NOT NULL,
                            notification_method TEXT NOT NULL,
                            reported_at TEXT NOT NULL,
                            status TEXT NOT NULL
                        )""");
                statement.executeUpdate("""
                        CREATE TABLE IF NOT EXISTS subscribers (
                            id TEXT PRIMARY KEY,
                            name TEXT NOT NULL,
                            role TEXT NOT NULL,
                            email TEXT,
                            phone TEXT,
                            department TEXT
                        )""");
                statement.executeUpdate("""
                        CREATE TABLE IF NOT EXISTS incident_subscriptions (
                            incident_id TEXT NOT NULL,
                            subscriber_id TEXT NOT NULL,
                            subscribed_at TEXT NOT NULL,
                            PRIMARY KEY (incident_id, subscriber_id),
                            FOREIGN KEY (incident_id) REFERENCES incidents(id) ON DELETE CASCADE,
                            FOREIGN KEY (subscriber_id) REFERENCES subscribers(id) ON DELETE CASCADE
                        )""");
                statement.executeUpdate("""
                        CREATE TABLE IF NOT EXISTS notifications (
                            id INTEGER PRIMARY KEY AUTOINCREMENT,
                            incident_id TEXT NOT NULL,
                            incident_title TEXT NOT NULL,
                            method TEXT NOT NULL,
                            recipient TEXT NOT NULL,
                            message TEXT NOT NULL,
                            created_at TEXT NOT NULL,
                            delivery_status TEXT NOT NULL,
                            is_read INTEGER NOT NULL DEFAULT 0,
                            FOREIGN KEY (incident_id) REFERENCES incidents(id) ON DELETE CASCADE
                        )""");
                statement.executeUpdate("""
                        CREATE TABLE IF NOT EXISTS activity_logs (
                            id INTEGER PRIMARY KEY AUTOINCREMENT,
                            incident_id TEXT NOT NULL,
                            event TEXT NOT NULL,
                            details TEXT,
                            created_at TEXT NOT NULL,
                            FOREIGN KEY (incident_id) REFERENCES incidents(id) ON DELETE CASCADE
                        )""");
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    public int update(String sql, Object... params) {
        try (Connection connection = connection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, params);
            return statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Database update failed: " + sql, e);
        }
    }

    public <T> List<T> query(String sql, RowMapper<T> mapper, Object... params) {
        List<T> results = new ArrayList<>();
        try (Connection connection = connection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, params);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    results.add(mapper.map(rs));
                }
            }
            return results;
        } catch (SQLException e) {
            throw new IllegalStateException("Database query failed: " + sql, e);
        }
    }

    public <T> Optional<T> queryOne(String sql, RowMapper<T> mapper, Object... params) {
        List<T> results = query(sql, mapper, params);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    private static void bind(PreparedStatement statement, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            statement.setObject(i + 1, params[i]);
        }
    }
}
