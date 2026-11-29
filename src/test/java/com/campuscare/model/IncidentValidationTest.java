package com.campuscare.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class IncidentValidationTest {

    private Incident validIncident() {
        Incident incident = new Incident();
        incident.setTitle("Broken projector");
        incident.setDescription("The classroom projector will not power on.");
        incident.setCategory(IncidentCategory.CLASSROOM_MAINTENANCE);
        incident.setLocation("Room 204");
        incident.setPriority(IncidentPriority.MEDIUM);
        incident.setReportedBy("Admin");
        incident.setNotificationMethod("Email");
        return incident;
    }

    private void assertErrorFor(java.util.function.Consumer<Incident> mutation, String expectedFragment) {
        Incident incident = validIncident();
        mutation.accept(incident);
        List<String> errors = incident.validate();
        assertTrue(errors.stream().anyMatch(e -> e.toLowerCase().contains(expectedFragment.toLowerCase())),
                () -> "Expected error containing '" + expectedFragment + "' but got " + errors);
    }

    @Test
    void blankRequiredFieldsAreRejected() {
        assertErrorFor(i -> i.setTitle("   "), "title");
        assertErrorFor(i -> i.setLocation(""), "location");
        assertErrorFor(i -> i.setDescription("\t"), "description");
        assertErrorFor(i -> i.setCategory(null), "category");
    }

    @Test
    void fullyPopulatedIncidentHasNoErrors() {
        assertTrue(validIncident().validate().isEmpty());
        assertFalse(new Incident().validate().isEmpty());
    }
}
