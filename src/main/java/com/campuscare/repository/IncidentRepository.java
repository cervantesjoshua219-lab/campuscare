package com.campuscare.repository;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.campuscare.database.DatabaseManager;
import com.campuscare.model.Incident;
import com.campuscare.model.IncidentCategory;
import com.campuscare.model.IncidentPriority;
import com.campuscare.model.IncidentStatus;
import com.campuscare.util.DateUtils;

/** DAO for incidents. All SQL uses bound parameters. */
public class IncidentRepository {

    private final DatabaseManager db;

    public IncidentRepository(DatabaseManager db) {
        this.db = db;
    }

    private static final String SELECT = """
            SELECT id, title, description, category, location, priority, reported_by,
                   notification_method, reported_at, status FROM incidents""";

    private static Incident map(java.sql.ResultSet rs) throws java.sql.SQLException {
        Incident incident = new Incident();
        incident.setId(rs.getString("id"));
        incident.setTitle(rs.getString("title"));
        incident.setDescription(rs.getString("description"));
        incident.setCategory(IncidentCategory.fromDisplayName(rs.getString("category")));
        incident.setLocation(rs.getString("location"));
        incident.setPriority(IncidentPriority.fromDisplayName(rs.getString("priority")));
        incident.setReportedBy(rs.getString("reported_by"));
        incident.setNotificationMethod(rs.getString("notification_method"));
        incident.setReportedAt(rs.getString("reported_at"));
        incident.setStatusSilently(IncidentStatus.fromDisplayName(rs.getString("status")));
        return incident;
    }

    public List<Incident> findAll() {
        return db.query(SELECT + " ORDER BY reported_at DESC, id DESC", IncidentRepository::map);
    }

    public Optional<Incident> findById(String id) {
        return db.queryOne(SELECT + " WHERE id = ?", IncidentRepository::map, id);
    }

    public void insert(Incident incident) {
        if (incident.getReportedAt() == null || incident.getReportedAt().isBlank()) {
            incident.setReportedAt(DateUtils.now());
        }
        db.update("""
                INSERT INTO incidents (id, title, description, category, location, priority,
                                       reported_by, notification_method, reported_at, status)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""",
                incident.getId(), incident.getTitle(), incident.getDescription(),
                incident.getCategory().displayName(), incident.getLocation(),
                incident.getPriority().displayName(), incident.getReportedBy(),
                incident.getNotificationMethod(), incident.getReportedAt(),
                incident.getStatus().displayName());
    }

    public void update(Incident incident) {
        db.update("""
                UPDATE incidents SET title = ?, description = ?, category = ?, location = ?,
                    priority = ?, reported_by = ?, notification_method = ?, status = ?
                WHERE id = ?""",
                incident.getTitle(), incident.getDescription(), incident.getCategory().displayName(),
                incident.getLocation(), incident.getPriority().displayName(), incident.getReportedBy(),
                incident.getNotificationMethod(), incident.getStatus().displayName(), incident.getId());
    }

    public void delete(String id) {
        db.update("DELETE FROM incidents WHERE id = ?", id);
    }

    public Map<IncidentStatus, Integer> statusCounts() {
        Map<IncidentStatus, Integer> counts = new EnumMap<>(IncidentStatus.class);
        for (IncidentStatus status : IncidentStatus.values()) {
            counts.put(status, 0);
        }
        for (String[] row : db.query("SELECT status, COUNT(*) FROM incidents GROUP BY status",
                rs -> new String[] { rs.getString(1), rs.getString(2) })) {
            counts.put(IncidentStatus.fromDisplayName(row[0]), Integer.parseInt(row[1]));
        }
        return counts;
    }

    /** Map of category to {total, resolved}. */
    public Map<IncidentCategory, int[]> categoryCounts() {
        Map<IncidentCategory, int[]> counts = new HashMap<>();
        for (IncidentCategory category : IncidentCategory.values()) {
            counts.put(category, new int[2]);
        }
        for (String[] row : db.query("""
                SELECT category, COUNT(*),
                       SUM(CASE WHEN status = 'Resolved' THEN 1 ELSE 0 END)
                FROM incidents GROUP BY category""",
                rs -> new String[] { rs.getString(1), rs.getString(2), rs.getString(3) })) {
            int[] values = counts.get(IncidentCategory.fromDisplayName(row[0]));
            values[0] = Integer.parseInt(row[1]);
            values[1] = Integer.parseInt(row[2]);
        }
        return counts;
    }

    public List<Incident> recent(int limit) {
        return db.query(SELECT + " ORDER BY reported_at DESC, id DESC LIMIT ?",
                IncidentRepository::map, limit);
    }

    public String nextId() {
        int max = 1000;
        for (String id : db.query("SELECT id FROM incidents", rs -> rs.getString(1))) {
            if (id != null && id.startsWith("INC-")) {
                try {
                    max = Math.max(max, Integer.parseInt(id.substring(4)));
                } catch (NumberFormatException ignored) {
                    // Non-numeric legacy IDs are ignored by the generator.
                }
            }
        }
        return String.format("INC-%d", max + 1);
    }

    public List<Incident> search(String text, String category, String priority, String status) {
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE 1=1");
        if (text != null && !text.isBlank()) {
            sql.append(" AND (title LIKE ? ESCAPE '\\' OR id LIKE ? ESCAPE '\\' OR location LIKE ? ESCAPE '\\')");
            String term = "%" + escapeLike(text.trim()) + "%";
            params.add(term);
            params.add(term);
            params.add(term);
        }
        if (category != null && !category.isBlank()) {
            sql.append(" AND category = ?");
            params.add(category);
        }
        if (priority != null && !priority.isBlank()) {
            sql.append(" AND priority = ?");
            params.add(priority);
        }
        if (status != null && !status.isBlank()) {
            sql.append(" AND status = ?");
            params.add(status);
        }
        sql.append(" ORDER BY reported_at DESC, id DESC");
        return db.query(sql.toString(), IncidentRepository::map, params.toArray());
    }

    private static String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
