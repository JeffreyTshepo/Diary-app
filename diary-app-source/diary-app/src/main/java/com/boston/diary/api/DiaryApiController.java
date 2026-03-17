package com.boston.diary.api;

import com.boston.diary.enums.Semester;
import com.boston.diary.exception.DiaryException;
import com.boston.diary.model.DiaryEntry;
import com.boston.diary.service.DiaryService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * REST API layer for diary entries.
 * All endpoints are under /api/entries.
 */
@RestController
@RequestMapping("/api/entries")
public class DiaryApiController {

    private final DiaryService diaryService;

    public DiaryApiController(DiaryService diaryService) {
        this.diaryService = diaryService;
    }

    // ── GET /api/entries?semester=...&from=...&to=... ─────────────────────────

    @GetMapping
    public ResponseEntity<List<DiaryEntry>> getEntries(
            @RequestParam(required = false) String semester,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {

        List<DiaryEntry> entries = diaryService.filterEntries(semester, from, to);
        return ResponseEntity.ok(entries);
    }

    // ── GET /api/entries/{id} ─────────────────────────────────────────────────

    @GetMapping("/{id}")
    public ResponseEntity<DiaryEntry> getEntryById(@PathVariable Long id) {
        DiaryEntry entry = diaryService.getEntryById(id);
        return ResponseEntity.ok(entry);
    }

    // ── POST /api/entries ─────────────────────────────────────────────────────

    @PostMapping
    public ResponseEntity<?> createEntry(@RequestBody Map<String, String> body) {
        try {
            DiaryEntry entry = mapBodyToEntry(body, null);
            DiaryEntry created = diaryService.createEntry(entry);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException | DiaryException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    // ── PUT /api/entries/{id} ─────────────────────────────────────────────────

    @PutMapping("/{id}")
    public ResponseEntity<?> updateEntry(@PathVariable Long id, @RequestBody Map<String, String> body) {
        try {
            DiaryEntry entry = mapBodyToEntry(body, id);
            DiaryEntry updated = diaryService.updateEntry(entry);
            return ResponseEntity.ok(updated);
        } catch (DiaryException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    // ── DELETE /api/entries/{id} ──────────────────────────────────────────────

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEntry(@PathVariable Long id) {
        try {
            diaryService.deleteEntry(id);
            return ResponseEntity.ok(Map.of("message", "Entry " + id + " deleted successfully."));
        } catch (DiaryException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
        }
    }

    // ── GET /api/entries/summary ──────────────────────────────────────────────

    @GetMapping("/summary")
    public ResponseEntity<Map<String, Long>> getSemesterSummary() {
        return ResponseEntity.ok(diaryService.getSemesterSummary());
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private DiaryEntry mapBodyToEntry(Map<String, String> body, Long id) {
        DiaryEntry entry = new DiaryEntry();
        if (id != null) entry.setId(id);

        String dateStr = body.get("entryDate");
        if (dateStr == null || dateStr.isBlank()) {
            throw new IllegalArgumentException("'entryDate' (YYYY-MM-DD) is required.");
        }
        entry.setEntryDate(LocalDate.parse(dateStr));

        String semStr = body.get("semester");
        if (semStr == null || semStr.isBlank()) {
            throw new IllegalArgumentException("'semester' is required.");
        }
        entry.setSemester(Semester.fromName(semStr));

        entry.setTitle(body.get("title"));
        entry.setDescription(body.get("description"));
        entry.setFutureTasks(body.get("futureTasks"));
        return entry;
    }
}
