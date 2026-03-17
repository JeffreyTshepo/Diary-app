package com.boston.diary.service;

import com.boston.diary.enums.Semester;
import com.boston.diary.exception.DiaryException;
import com.boston.diary.model.DiaryEntry;
import com.boston.diary.repository.DiaryRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service layer containing business logic, validation, and stream-based analytics.
 */
@Service
public class DiaryService {

    private final DiaryRepository repository;

    public DiaryService(DiaryRepository repository) {
        this.repository = repository;
    }

    // ── CREATE ───────────────────────────────────────────────────────────────

    public DiaryEntry createEntry(DiaryEntry entry) {
        validateEntry(entry);
        entry.setCreatedAt(java.time.LocalDateTime.now()); // auto-set timestamp
        return repository.insert(entry);
    }

    // ── READ ─────────────────────────────────────────────────────────────────

    public List<DiaryEntry> getAllEntries() {
        return repository.findAll();
    }

    public DiaryEntry getEntryById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> DiaryException.notFound(id));
    }

    public Optional<DiaryEntry> findById(Long id) {
        return repository.findById(id);
    }

    public List<DiaryEntry> getEntriesBySemester(String semesterName) {
        Semester semester = parseSemester(semesterName);
        return repository.findBySemester(semester);
    }

    public List<DiaryEntry> getEntriesByDateRange(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("'from' date must not be after 'to' date.");
        }
        return repository.findByDateRange(from, to);
    }

    /**
     * Combined filter: semester, date range – all parameters are optional.
     */
    public List<DiaryEntry> filterEntries(String semesterName, LocalDate from, LocalDate to) {
        boolean hasSemester = semesterName != null && !semesterName.isBlank();
        boolean hasDateRange = from != null && to != null;

        if (hasSemester && hasDateRange) {
            Semester semester = parseSemester(semesterName);
            return repository.findBySemesterAndDateRange(semester, from, to);
        } else if (hasSemester) {
            return repository.findBySemester(parseSemester(semesterName));
        } else if (hasDateRange) {
            return repository.findByDateRange(from, to);
        } else {
            return repository.findAll();
        }
    }

    public List<DiaryEntry> searchByTitle(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            throw new IllegalArgumentException("Search keyword must not be empty.");
        }
        return repository.findByTitleContaining(keyword);
    }

    // ── UPDATE ───────────────────────────────────────────────────────────────

    public DiaryEntry updateEntry(DiaryEntry entry) {
        validateEntry(entry);
        if (entry.getId() == null) {
            throw new IllegalArgumentException("Entry id is required for update.");
        }
        return repository.update(entry);
    }

    // ── DELETE ───────────────────────────────────────────────────────────────

    public void deleteEntry(Long id) {
        repository.deleteById(id);
    }

    // ── LAMBDA & STREAM ANALYTICS ─────────────────────────────────────────────

    /**
     * Returns total entry count per semester using Streams.
     * Demonstrates groupingBy + counting collectors.
     */
    public Map<Semester, Long> getTotalEntriesPerSemester() {
        return repository.findAll().stream()
                .collect(Collectors.groupingBy(DiaryEntry::getSemester, Collectors.counting()));
    }

    /**
     * Returns a summary list of semesters including those with zero entries.
     */
    public Map<String, Long> getSemesterSummary() {
        Map<Semester, Long> countsMap = getTotalEntriesPerSemester();
        // Ensure every defined semester appears (even with 0 entries)
        return Arrays.stream(Semester.values())
                .collect(Collectors.toMap(
                        Semester::getDisplayName,
                        s -> countsMap.getOrDefault(s, 0L)
                ));
    }

    /**
     * Returns the most recent N entries using Stream limit.
     */
    public List<DiaryEntry> getRecentEntries(int limit) {
        return repository.findAll().stream()
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * Total number of entries in the database.
     */
    public long getTotalEntryCount() {
        return repository.countAll();
    }

    // ── VALIDATION ────────────────────────────────────────────────────────────

    private void validateEntry(DiaryEntry entry) {
        if (entry == null) {
            throw new IllegalArgumentException("DiaryEntry must not be null.");
        }
        if (entry.getTitle() == null || entry.getTitle().isBlank()) {
            throw new IllegalArgumentException("Title must not be blank.");
        }
        if (entry.getTitle().length() > 200) {
            throw new IllegalArgumentException("Title must not exceed 200 characters.");
        }
        if (entry.getDescription() == null || entry.getDescription().isBlank()) {
            throw new IllegalArgumentException("Description must not be blank.");
        }
        if (entry.getEntryDate() == null) {
            throw new IllegalArgumentException("Entry date must not be null.");
        }
        if (entry.getSemester() == null) {
            throw new IllegalArgumentException("Semester must not be null.");
        }
    }

    private Semester parseSemester(String semesterName) {
        try {
            return Semester.fromName(semesterName);
        } catch (IllegalArgumentException ex) {
            throw DiaryException.invalidSemester(semesterName);
        }
    }
}
