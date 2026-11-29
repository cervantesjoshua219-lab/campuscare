package com.campuscare.strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.campuscare.model.Incident;
import com.campuscare.model.NotificationRecord;
import com.campuscare.repository.NotificationRepository;

class NotificationServiceTest {

    private static class FakeRepository implements NotificationRepository {
        final List<NotificationRecord> records = new ArrayList<>();

        @Override
        public void insert(NotificationRecord record) {
            records.add(record);
        }

        @Override
        public List<NotificationRecord> findAll() {
            return records;
        }

        @Override
        public List<NotificationRecord> search(String query, String method, String status) {
            return records;
        }

        @Override
        public void markAllRead() {
        }

        @Override
        public Map<String, Integer> countByMethod() {
            return Map.of();
        }

        @Override
        public int unreadCount() {
            return records.size();
        }
    }

    private Incident incident() {
        Incident incident = new Incident();
        incident.setId("INC-1001");
        incident.setTitle("Wi-Fi down");
        incident.setReportedBy("Prof. Ada");
        return incident;
    }

    @Test
    void strategyMethodNamesAreExact() {
        assertEquals("Email", new EmailNotificationStrategy().methodName());
        assertEquals("SMS", new SMSNotificationStrategy().methodName());
        assertEquals("In-App", new InAppNotificationStrategy().methodName());
    }

    @Test
    void notifyUsesActiveStrategyAndRecordsOneNotification() {
        FakeRepository repository = new FakeRepository();
        NotificationService service = new NotificationService(repository);
        service.setStrategyFor("Email");
        service.notify(incident(), "Incident created");

        assertEquals(1, repository.records.size());
        NotificationRecord record = repository.records.get(0);
        assertEquals("Email", record.getMethod());
        assertEquals("Prof. Ada", record.getRecipient());
        assertEquals("Incident created", record.getMessage());
        assertEquals("Simulated", record.getDeliveryStatus());
        assertTrue(service.activeStrategy() instanceof EmailNotificationStrategy);
    }

    @Test
    void setStrategyForHandlesAllThreeMethods() {
        NotificationService service = new NotificationService(new FakeRepository());
        service.setStrategyFor("SMS");
        assertEquals("SMS", service.activeStrategy().methodName());
        service.setStrategyFor("In-App");
        assertEquals("In-App", service.activeStrategy().methodName());
    }
}
