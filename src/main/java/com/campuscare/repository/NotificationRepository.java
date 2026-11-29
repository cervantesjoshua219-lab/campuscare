package com.campuscare.repository;

import java.util.List;
import java.util.Map;

import com.campuscare.model.NotificationRecord;

/** Persistence contract for simulated notification history. */
public interface NotificationRepository {

    void insert(NotificationRecord record);

    List<NotificationRecord> findAll();

    List<NotificationRecord> search(String query, String method, String status);

    void markAllRead();

    Map<String, Integer> countByMethod();

    int unreadCount();
}
