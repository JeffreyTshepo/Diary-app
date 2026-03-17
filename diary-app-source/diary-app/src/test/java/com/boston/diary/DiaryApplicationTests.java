package com.boston.diary;

import com.boston.diary.enums.Semester;
import com.boston.diary.exception.DiaryException;
import com.boston.diary.model.DiaryEntry;
import com.boston.diary.repository.DiaryRepository;
import com.boston.diary.service.DiaryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for the Diary Application.
 * Uses the real H2 in-memory database (schema.sql is loaded automatically).
 *
 * @Transactional rolls back each test so tests remain isolated.
 */
@SpringBootTest
@Transactional
class DiaryApplicationTests {

    @Autowired
    private DiaryService diaryService;

    @Autowired
    private DiaryRepository diaryRepository;

    // ── Test 1: Context loads ─────────────────────────────────────────────────

    @Test
    @DisplayName("Spring application context loads successfully")
    void contextLoads() {
        assertNotNull(diaryService, "DiaryService bean should be present");
        assertNotNull(diaryRepository, "DiaryRepository bean should be present");
    }

    // ── Test 2: Create and retrieve entry ─────────────────────────────────────

    @Test
    @DisplayName("Create a diary entry and retrieve it by ID")
    void createAndRetrieveEntry() {
        DiaryEntry entry = new DiaryEntry(
                LocalDate.of(2026, 3, 10),
                Semester.SEMESTER_1_2026,
                "JUnit Test Entry",
                "This entry was created in a unit test to verify CRUD operations.",
                "Write more tests."
        );

        DiaryEntry saved = diaryService.createEntry(entry);

        assertNotNull(saved.getId(), "Saved entry should have a generated ID");
        assertEquals("JUnit Test Entry", saved.getTitle());
        assertEquals(Semester.SEMESTER_1_2026, saved.getSemester());
        assertNotNull(saved.getCreatedAt(), "createdAt should be auto-set");

        // Retrieve by ID
        DiaryEntry found = diaryService.getEntryById(saved.getId());
        assertEquals(saved.getId(), found.getId());
        assertEquals("JUnit Test Entry", found.getTitle());
    }

    // ── Test 3: Validation – blank title ─────────────────────────────────────

    @Test
    @DisplayName("Creating an entry with a blank title throws IllegalArgumentException")
    void createEntryBlankTitleThrows() {
        DiaryEntry entry = new DiaryEntry(
                LocalDate.now(),
                Semester.SEMESTER_1_2026,
                "",   // blank title
                "Some description",
                null
        );

        assertThrows(IllegalArgumentException.class,
                () -> diaryService.createEntry(entry),
                "Blank title should trigger IllegalArgumentException");
    }

    // ── Test 4: Validation – null description ─────────────────────────────────

    @Test
    @DisplayName("Creating an entry with a null description throws IllegalArgumentException")
    void createEntryNullDescriptionThrows() {
        DiaryEntry entry = new DiaryEntry(
                LocalDate.now(),
                Semester.SEMESTER_1_2026,
                "Valid Title",
                null,   // null description
                null
        );

        assertThrows(IllegalArgumentException.class,
                () -> diaryService.createEntry(entry));
    }

    // ── Test 5: Update entry ──────────────────────────────────────────────────

    @Test
    @DisplayName("Update an existing diary entry")
    void updateEntry() {
        DiaryEntry entry = diaryService.createEntry(new DiaryEntry(
                LocalDate.of(2026, 4, 1),
                Semester.SEMESTER_1_2026,
                "Original Title",
                "Original description for testing update functionality.",
                ""
        ));

        entry.setTitle("Updated Title");
        entry.setDescription("Updated description after edit.");
        DiaryEntry updated = diaryService.updateEntry(entry);

        assertEquals("Updated Title", updated.getTitle());
        assertEquals("Updated description after edit.", updated.getDescription());
    }

    // ── Test 6: Delete entry ──────────────────────────────────────────────────

    @Test
    @DisplayName("Delete a diary entry; subsequent lookup throws DiaryException")
    void deleteEntry() {
        DiaryEntry entry = diaryService.createEntry(new DiaryEntry(
                LocalDate.of(2026, 5, 5),
                Semester.SEMESTER_1_2026,
                "Entry to Delete",
                "This entry will be deleted.",
                ""
        ));
        Long id = entry.getId();

        diaryService.deleteEntry(id);

        assertThrows(DiaryException.class,
                () -> diaryService.getEntryById(id),
                "Retrieving deleted entry should throw DiaryException");
    }

    // ── Test 7: Delete non-existent entry ─────────────────────────────────────

    @Test
    @DisplayName("Deleting a non-existent entry throws DiaryException")
    void deleteNonExistentEntryThrows() {
        assertThrows(DiaryException.class,
                () -> diaryService.deleteEntry(99999L));
    }

    // ── Test 8: Filter by semester ────────────────────────────────────────────

    @Test
    @DisplayName("Filter entries by semester returns only matching entries")
    void filterBySemester() {
        // Create entries in two different semesters
        diaryService.createEntry(new DiaryEntry(
                LocalDate.of(2025, 3, 1), Semester.SEMESTER_1_2025,
                "Sem1 Entry A", "Description A", ""));
        diaryService.createEntry(new DiaryEntry(
                LocalDate.of(2025, 3, 15), Semester.SEMESTER_1_2025,
                "Sem1 Entry B", "Description B", ""));
        diaryService.createEntry(new DiaryEntry(
                LocalDate.of(2025, 8, 1), Semester.SEMESTER_2_2025,
                "Sem2 Entry", "Description C", ""));

        List<DiaryEntry> sem1Entries = diaryService.getEntriesBySemester("SEMESTER_1_2025");

        assertTrue(sem1Entries.stream()
                .allMatch(e -> e.getSemester() == Semester.SEMESTER_1_2025),
                "All returned entries should belong to SEMESTER_1_2025");
    }

    // ── Test 9: Stream – getTotalEntriesPerSemester ───────────────────────────

    @Test
    @DisplayName("Stream analytics: getTotalEntriesPerSemester counts correctly")
    void totalEntriesPerSemesterStream() {
        // Clear any pre-loaded data effect by checking relative counts
        long before = diaryService.getTotalEntriesPerSemester()
                .getOrDefault(Semester.SEMESTER_1_2026, 0L);

        diaryService.createEntry(new DiaryEntry(
                LocalDate.of(2026, 2, 1), Semester.SEMESTER_1_2026,
                "Stream Test 1", "Desc", ""));
        diaryService.createEntry(new DiaryEntry(
                LocalDate.of(2026, 2, 2), Semester.SEMESTER_1_2026,
                "Stream Test 2", "Desc", ""));

        Map<Semester, Long> counts = diaryService.getTotalEntriesPerSemester();
        long after = counts.getOrDefault(Semester.SEMESTER_1_2026, 0L);

        assertEquals(before + 2, after,
                "Count for SEMESTER_1_2026 should have increased by 2");
    }

    // ── Test 10: Semester enum parsing ────────────────────────────────────────

    @Test
    @DisplayName("Semester.fromName throws IllegalArgumentException for unknown value")
    void semesterFromNameInvalidThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> Semester.fromName("INVALID_SEMESTER"));
    }

    @Test
    @DisplayName("Semester.fromName correctly parses valid semester name")
    void semesterFromNameValid() {
        Semester s = Semester.fromName("SEMESTER_2_2025");
        assertEquals(Semester.SEMESTER_2_2025, s);
        assertEquals("Semester 2 - 2025", s.getDisplayName());
    }

    // ── Test 11: Date range filter ────────────────────────────────────────────

    @Test
    @DisplayName("Filter by date range returns only entries within range")
    void filterByDateRange() {
        diaryService.createEntry(new DiaryEntry(
                LocalDate.of(2026, 1, 10), Semester.SEMESTER_1_2026,
                "In Range", "Desc", ""));
        diaryService.createEntry(new DiaryEntry(
                LocalDate.of(2025, 6, 1), Semester.SEMESTER_1_2025,
                "Out of Range", "Desc", ""));

        List<DiaryEntry> results = diaryService.getEntriesByDateRange(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 12, 31));

        assertTrue(results.stream()
                .allMatch(e -> !e.getEntryDate().isBefore(LocalDate.of(2026, 1, 1)) &&
                               !e.getEntryDate().isAfter(LocalDate.of(2026, 12, 31))),
                "All results should fall within the specified date range");
    }
}
