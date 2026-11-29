package com.campuscare.repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.campuscare.database.DatabaseManager;
import com.campuscare.model.NotificationRecord;

/** SQLite-backed notification history. */
public class SqliteNotificationRepository implements NotificationRepository {

    private final DatabaseManager db;

    public SqliteNotificationRepository(DatabaseManager db) {
        this.db = db;
    }

    private static final String SELECT = """
            SELECT id, incident_id, incident_title, method, recipient, message,
                   created_at, delivery_status, is_read FROM notifications""";

    private static NotificationRecord map(java.sql.ResultSet rs) throws java.sql.SQLException {
        NotificationRecord record = new NotificationRecord();
        record.setId(rs.getLong("id"));
        record.setIncidentId(rs.getString("incident_id"));
        record.setIncidentTitle(rs.getString("incident_title"));
        record.setMethod(rs.getString("method"));
        record.setRecipient(rs.getString("recipient"));
        record.setMessage(rs.getString("message"));
        record.setCreatedAt(rs.getString("created_at"));
        record.setDeliveryStatus(rs.getString("delivery_status"));
        record.setRead(rs.getInt("is_read") == 1);
        return record;
    }

    @Override
    public void insert(NotificationRecord record) {
        db.update("""
                INSERT INTO notifications (incident_id, incident_title, method, recipient,
                                           message, created_at, delivery_status, is_read)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)""",
                record.getIncidentId(), record.getIncidentTitle(), record.getMethod(),
                record.getRecipient(), record.getMessage(), record.getCreatedAt(),
                record.getDeliveryStatus(), record.isRead() ? 1 : 0);
    }

    @Override
    public List<NotificationRecord> findAll() {
        return db.query(SELECT + " ORDER BY created_at DESC, id DESC", SqliteNotificationRepository::map);
    }

    @Override
    public List<NotificationRecord> search(String query, String method, String status) {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (query != null && !query.isBlank()) {
            sql.append(" AND (incident_title LIKE ? ESCAPE '\\' OR recipient LIKE ? ESCAPE '\\' OR message LIKE ? ESCAPE '\\')");
            String term = "%" + query.trim().replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
            params.add(term);
            params.add(term);
            params.add(term);
        }
        if (method != null && !method.isBlank() && !"All".equals(method)) {
            sql.append(" AND method = ?");
            params.add(method);
        }
        if (status != null && !status.isBlank() && !"All".equals(status)) {
            sql.append(" AND delivery_status = ?");
            params.add(status);
        }
        sql.append(" ORDER BY created_at DESC, id DESC");
        return db.query(sql.toString(), SqliteNotificationRepository::map, params.toArray());
    }

    @Override
    public void markAllRead() {
        db.update("UPDATE notifications SET is_read = 1 WHERE is_read = 0");
    }

    @Override
    public Map<String, Integer> countByMethod() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String[] row : db.query("SELECT method, COUNT(*) FROM notifications GROUP BY method",
                rs -> new String[] { rs.getString(1), rs.getString(2) })) {
            counts.put(row[0], Integer.parseInt(row[1]));
        }
        return counts;
    }

    @Override
    public int unreadCount() {
        return db.queryOne("SELECT COUNT(*) FROM notifications WHERE is_read = 0", rs -> rs.getInt(1)).orElse(0);
    }
}
