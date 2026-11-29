package com.campuscare.model;

public enum IncidentStatus {
    REPORTED("Reported"),
    IN_PROGRESS("In Progress"),
    RESOLVED("Resolved");

    private final String displayName;

    IncidentStatus(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    public static IncidentStatus fromDisplayName(String value) {
        for (IncidentStatus status : values()) {
            if (status.displayName.equalsIgnoreCase(value) || status.name().equalsIgnoreCase(value)) {
                return status;
            }
        }
        return REPORTED;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
