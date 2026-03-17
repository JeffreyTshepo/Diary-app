package com.boston.diary.exception;

/**
 * Custom exception for diary-specific business rule violations.
 * Used instead of generic exceptions to give clearer error context.
 */
public class DiaryException extends RuntimeException {

    private final String errorCode;

    public DiaryException(String message) {
        super(message);
        this.errorCode = "DIARY_ERROR";
    }

    public DiaryException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public DiaryException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "DIARY_ERROR";
    }

    public String getErrorCode() {
        return errorCode;
    }

    // ── Common factory methods ──────────────────────────────────────────────

    public static DiaryException notFound(Long id) {
        return new DiaryException("ENTRY_NOT_FOUND",
                "Diary entry with id " + id + " was not found.");
    }

    public static DiaryException invalidDate(String detail) {
        return new DiaryException("INVALID_DATE",
                "Invalid entry date: " + detail);
    }

    public static DiaryException invalidSemester(String semester) {
        return new DiaryException("INVALID_SEMESTER",
                "Invalid semester value: '" + semester + "'");
    }
}
