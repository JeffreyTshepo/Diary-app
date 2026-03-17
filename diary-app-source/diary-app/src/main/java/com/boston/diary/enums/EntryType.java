package com.boston.diary.enums;

/**
 * Enum representing the type/category of a diary entry.
 * Replaces magic strings for entry classification.
 */
public enum EntryType {

    REFLECTION("Reflection"),
    EXPERIENCE("Experience"),
    FUTURE_TASK("Future Task"),
    ACADEMIC_PROGRESS("Academic Progress"),
    GENERAL("General");

    private final String displayName;

    EntryType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static EntryType fromName(String name) {
        if (name == null || name.isBlank()) {
            return GENERAL;
        }
        try {
            return EntryType.valueOf(name.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Unknown entry type: '" + name + "'");
        }
    }

    @Override
    public String toString() {
        return displayName;
    }
}
