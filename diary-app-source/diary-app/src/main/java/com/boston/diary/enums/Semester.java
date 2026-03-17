package com.boston.diary.enums;

/**
 * Enum representing academic semesters.
 * Using an enum eliminates magic strings/numbers throughout the codebase.
 */
public enum Semester {

    SEMESTER_1_2025("Semester 1 - 2025", 2025, 1),
    SEMESTER_2_2025("Semester 2 - 2025", 2025, 2),
    SEMESTER_1_2026("Semester 1 - 2026", 2026, 1),
    SEMESTER_2_2026("Semester 2 - 2026", 2026, 2);

    private final String displayName;
    private final int year;
    private final int semesterNumber;

    Semester(String displayName, int year, int semesterNumber) {
        this.displayName = displayName;
        this.year = year;
        this.semesterNumber = semesterNumber;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getYear() {
        return year;
    }

    public int getSemesterNumber() {
        return semesterNumber;
    }

    /**
     * Parse a semester from its name string safely.
     *
     * @param name the enum name (e.g. "SEMESTER_1_2025")
     * @return the corresponding Semester
     * @throws IllegalArgumentException if name does not match any semester
     */
    public static Semester fromName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Semester name must not be null or blank");
        }
        try {
            return Semester.valueOf(name.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Unknown semester: '" + name + "'. Valid values: " +
                    java.util.Arrays.toString(Semester.values()));
        }
    }

    @Override
    public String toString() {
        return displayName;
    }
}
