package com.campuscare.repository;

import java.util.List;
import java.util.Optional;

import com.campuscare.database.DatabaseManager;
import com.campuscare.model.Subscriber;

/** DAO for subscribers and incident subscriptions. */
public class SubscriberRepository {

    private final DatabaseManager db;

    public SubscriberRepository(DatabaseManager db) {
        this.db = db;
    }

    private static final String SELECT = """
            SELECT id, name, role, email, phone, department FROM subscribers""";

    private static Subscriber map(java.sql.ResultSet rs) throws java.sql.SQLException {
        Subscriber subscriber = new Subscriber();
        subscriber.setId(rs.getString("id"));
        subscriber.setName(rs.getString("name"));
        subscriber.setRole(rs.getString("role"));
        subscriber.setEmail(rs.getString("email"));
        subscriber.setPhone(rs.getString("phone"));
        subscriber.setDepartment(rs.getString("department"));
        return subscriber;
    }

    public List<Subscriber> findAll() {
        return db.query(SELECT + " ORDER BY name", SubscriberRepository::map);
    }

    public Optional<Subscriber> findById(String id) {
        return db.queryOne(SELECT + " WHERE id = ?", SubscriberRepository::map, id);
    }

    public List<Subscriber> findByIncident(String incidentId) {
        return db.query("""
                SELECT s.id, s.name, s.role, s.email, s.phone, s.department
                FROM subscribers s JOIN incident_subscriptions i ON i.subscriber_id = s.id
                WHERE i.incident_id = ? ORDER BY s.name""",
                SubscriberRepository::map, incidentId);
    }

    public void insert(Subscriber subscriber) {
        db.update("""
                INSERT INTO subscribers (id, name, role, email, phone, department)
                VALUES (?, ?, ?, ?, ?, ?)""",
                subscriber.getId(), subscriber.getName(), subscriber.getRole(),
                subscriber.getEmail(), subscriber.getPhone(), subscriber.getDepartment());
    }

    public void update(Subscriber subscriber) {
        db.update("""
                UPDATE subscribers SET name = ?, role = ?, email = ?, phone = ?, department = ?
                WHERE id = ?""",
                subscriber.getName(), subscriber.getRole(), subscriber.getEmail(),
                subscriber.getPhone(), subscriber.getDepartment(), subscriber.getId());
    }

    public void delete(String id) {
        db.update("DELETE FROM subscribers WHERE id = ?", id);
    }

    public boolean isSubscribed(String incidentId, String subscriberId) {
        return db.queryOne("""
                SELECT subscriber_id FROM incident_subscriptions
                WHERE incident_id = ? AND subscriber_id = ?""",
                rs -> rs.getString(1), incidentId, subscriberId).isPresent();
    }

    public void subscribe(String incidentId, String subscriberId) {
        db.update("""
                INSERT OR IGNORE INTO incident_subscriptions (incident_id, subscriber_id, subscribed_at)
                VALUES (?, ?, ?)""", incidentId, subscriberId, com.campuscare.util.DateUtils.now());
    }

    public void unsubscribe(String incidentId, String subscriberId) {
        db.update("DELETE FROM incident_subscriptions WHERE incident_id = ? AND subscriber_id = ?",
                incidentId, subscriberId);
    }

    public int count() {
        return db.queryOne("SELECT COUNT(*) FROM subscribers", rs -> rs.getInt(1)).orElse(0);
    }
}
