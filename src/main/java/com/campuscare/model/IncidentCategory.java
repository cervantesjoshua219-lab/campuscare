package com.campuscare.model;

public enum IncidentCategory {
    IT("IT / Internet"),
    LABORATORY("Laboratory Equipment"),
    CLASSROOM_MAINTENANCE("Classroom Maintenance"),
    ELECTRICAL("Electrical"),
    SECURITY("Security"),
    OTHER("Other");

    private final String displayName;

    IncidentCategory(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    public static IncidentCategory fromDisplayName(String value) {
        for (IncidentCategory category : values()) {
            if (category.displayName.equalsIgnoreCase(value) || category.name().equalsIgnoreCase(value)) {
                return category;
            }
        }
        return OTHER;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
