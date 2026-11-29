package com.campuscare.repository;

import java.util.List;

import com.campuscare.database.DatabaseManager;
import com.campuscare.model.ActivityLog;
import com.campuscare.util.DateUtils;

/** DAO for the incident activity timeline. */
public class ActivityRepository {

    private final DatabaseManager db;

    public ActivityRepository(DatabaseManager db) {
        this.db = db;
    }

    public void insert(ActivityLog log) {
        if (log.getCreatedAt() == null || log.getCreatedAt().isBlank()) {
            log.setCreatedAt(DateUtils.now());
        }
        db.update("""
                INSERT INTO activity_logs (incident_id, event, details, created_at)
                VALUES (?, ?, ?, ?)""",
                log.getIncidentId(), log.getEvent(), log.getDetails(), log.getCreatedAt());
    }

    public List<ActivityLog> findByIncident(String incidentId) {
        return db.query("""
                SELECT id, incident_id, event, details, created_at FROM activity_logs
                WHERE incident_id = ? ORDER BY created_at DESC, id DESC""",
                rs -> {
                    ActivityLog log = new ActivityLog();
                    log.setId(rs.getLong("id"));
                    log.setIncidentId(rs.getString("incident_id"));
                    log.setEvent(rs.getString("event"));
                    log.setDetails(rs.getString("details"));
                    log.setCreatedAt(rs.getString("created_at"));
                    return log;
                }, incidentId);
    }

    public List<ActivityLog> recent(int limit) {
        return db.query("""
                SELECT id, incident_id, event, details, created_at FROM activity_logs
                ORDER BY created_at DESC, id DESC LIMIT ?""",
                rs -> {
                    ActivityLog log = new ActivityLog();
                    log.setId(rs.getLong("id"));
                    log.setIncidentId(rs.getString("incident_id"));
                    log.setEvent(rs.getString("event"));
                    log.setDetails(rs.getString("details"));
                    log.setCreatedAt(rs.getString("created_at"));
                    return log;
                }, limit);
    }
}
