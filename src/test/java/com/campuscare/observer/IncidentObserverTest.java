package com.campuscare.observer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.campuscare.model.Incident;
import com.campuscare.model.IncidentStatus;
import com.campuscare.model.Subscriber;

class IncidentObserverTest {

    private static Subscriber subscriber(String id, String name, String role) {
        Subscriber subscriber = new Subscriber();
        subscriber.setId(id);
        subscriber.setName(name);
        subscriber.setRole(role);
        return subscriber;
    }

    @Test
    void subscribedObserversAreNotifiedAndUnsubscribedAreSilent() {
        Incident incident = new Incident();
        incident.setId("INC-1001");
        incident.setTitle("Lab PC failure");

        AbstractIncidentObserver labTech = ObserverFactory.create(
                subscriber("SUB-1", "Laboratory Technician", "Laboratory Technician"));
        AbstractIncidentObserver itSupport = ObserverFactory.create(
                subscriber("SUB-2", "IT Support Staff", "IT Support Staff"));
        AbstractIncidentObserver coordinator = ObserverFactory.create(
                subscriber("SUB-3", "Department Coordinator", "Department Coordinator"));

        incident.subscribe(labTech);
        incident.subscribe(itSupport);
        incident.subscribe(coordinator);

        incident.setStatus(IncidentStatus.IN_PROGRESS);
        assertEquals(1, labTech.updates().size());
        assertEquals(1, itSupport.updates().size());
        assertEquals(1, coordinator.updates().size());

        incident.unsubscribe(labTech);
        incident.setStatus(IncidentStatus.RESOLVED);
        assertEquals(1, labTech.updates().size());
        assertEquals(2, itSupport.updates().size());
        assertEquals(2, coordinator.updates().size());
        assertEquals("In Progress → Resolved", incident.getLastUpdateMessage());
    }

    @Test
    void invalidTransitionsRejected() {
        Incident incident = new Incident();
        assertThrows(IllegalArgumentException.class, () -> incident.setStatus(IncidentStatus.RESOLVED));
        incident.setStatus(IncidentStatus.IN_PROGRESS);
        assertThrows(IllegalArgumentException.class, () -> incident.setStatus(IncidentStatus.IN_PROGRESS));
        assertThrows(IllegalArgumentException.class, () -> incident.setStatus(IncidentStatus.REPORTED));
    }
}
