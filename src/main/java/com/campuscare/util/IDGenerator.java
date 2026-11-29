package com.campuscare.util;

import java.util.Collection;

/** Generates the next human-readable ID for new records. */
public final class IDGenerator {

    private IDGenerator() {
    }

    public static String nextSubscriberId(Collection<String> existingIds) {
        int max = 0;
        for (String id : existingIds) {
            if (id != null && id.startsWith("SUB-")) {
                try {
                    max = Math.max(max, Integer.parseInt(id.substring(4)));
                } catch (NumberFormatException ignored) {
                    // Ignore non-numeric legacy IDs.
                }
            }
        }
        return String.format("SUB-%03d", max + 1);
    }
}
