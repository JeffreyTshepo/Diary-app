package com.boston.diary.model;

import com.boston.diary.enums.Semester;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entity representing a single diary entry.
 * Uses LocalDate / LocalDateTime for precise, timezone-aware date handling.
 */
public class DiaryEntry {

    private Long id;
    private LocalDate entryDate;       // Date the entry is about
    private Semester semester;         // Enum – no magic strings
    private String title;              // Topic / heading
    private String description;        // Main body of the entry
    private String futureTasks;        // Tasks to complete later
    private LocalDateTime createdAt;   // Auto-set on creation

    // ── Constructors ────────────────────────────────────────────────────────

    public DiaryEntry() {
        this.createdAt = LocalDateTime.now();
    }

    public DiaryEntry(LocalDate entryDate, Semester semester,
                      String title, String description, String futureTasks) {
        this.entryDate   = entryDate;
        this.semester    = semester;
        this.title       = title;
        this.description = description;
        this.futureTasks = futureTasks;
        this.createdAt   = LocalDateTime.now(); // Auto-set
    }

    // ── Getters & Setters ────────────────────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDate getEntryDate() { return entryDate; }
    public void setEntryDate(LocalDate entryDate) { this.entryDate = entryDate; }

    public Semester getSemester() { return semester; }
    public void setSemester(Semester semester) { this.semester = semester; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getFutureTasks() { return futureTasks; }
    public void setFutureTasks(String futureTasks) { this.futureTasks = futureTasks; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    // ── Convenience ─────────────────────────────────────────────────────────

    @Override
    public String toString() {
        return "DiaryEntry{" +
                "id=" + id +
                ", entryDate=" + entryDate +
                ", semester=" + semester +
                ", title='" + title + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
