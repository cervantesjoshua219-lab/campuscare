package com.campuscare.service;

import java.util.List;
import java.util.Map;

import com.campuscare.model.NotificationRecord;
import com.campuscare.repository.NotificationRepository;

/** Read/filter operations for the notification center. */
public class NotificationHistoryService {

    private final NotificationRepository repository;

    public NotificationHistoryService(NotificationRepository repository) {
        this.repository = repository;
    }

    public List<NotificationRecord> findAll() {
        return repository.findAll();
    }

    public List<NotificationRecord> search(String query, String method, String status) {
        return repository.search(query, method, status);
    }

    public void markAllRead() {
        repository.markAllRead();
    }

    public Map<String, Integer> countByMethod() {
        return repository.countByMethod();
    }

    public int unreadCount() {
        return repository.unreadCount();
    }
}
