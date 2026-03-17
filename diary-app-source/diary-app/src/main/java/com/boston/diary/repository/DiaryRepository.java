package com.boston.diary.repository;

import com.boston.diary.enums.Semester;
import com.boston.diary.exception.DiaryException;
import com.boston.diary.model.DiaryEntry;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * JDBC repository for full CRUD operations on diary_entry table.
 */
@Repository
public class DiaryRepository {

    private final JdbcTemplate jdbc;

    public DiaryRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // ── RowMapper ────────────────────────────────────────────────────────────

    private final RowMapper<DiaryEntry> rowMapper = (rs, rowNum) -> {
        DiaryEntry entry = new DiaryEntry();
        entry.setId(rs.getLong("id"));
        entry.setEntryDate(rs.getDate("entry_date").toLocalDate());
        entry.setSemester(Semester.fromName(rs.getString("semester")));
        entry.setTitle(rs.getString("title"));
        entry.setDescription(rs.getString("description"));
        entry.setFutureTasks(rs.getString("future_tasks"));
        Timestamp ts = rs.getTimestamp("created_at");
        entry.setCreatedAt(ts != null ? ts.toLocalDateTime() : LocalDateTime.now());
        return entry;
    };

    // ── CREATE ───────────────────────────────────────────────────────────────

    /**
     * Insert a new diary entry and return the generated id.
     */
    public DiaryEntry insert(DiaryEntry entry) {
        String sql = """
                INSERT INTO diary_entry (entry_date, semester, title, description, future_tasks, created_at)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setDate(1, Date.valueOf(entry.getEntryDate()));
            ps.setString(2, entry.getSemester().name());
            ps.setString(3, entry.getTitle());
            ps.setString(4, entry.getDescription());
            ps.setString(5, entry.getFutureTasks());
            ps.setTimestamp(6, Timestamp.valueOf(
                    entry.getCreatedAt() != null ? entry.getCreatedAt() : LocalDateTime.now()));
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key == null) {
            throw new DiaryException("INSERT_FAILED", "Failed to obtain generated key after insert.");
        }
        entry.setId(key.longValue());
        return entry;
    }

    // ── READ ─────────────────────────────────────────────────────────────────

    /**
     * Retrieve all entries ordered by entry_date descending.
     */
    public List<DiaryEntry> findAll() {
        return jdbc.query(
                "SELECT * FROM diary_entry ORDER BY entry_date DESC",
                rowMapper);
    }

    /**
     * Retrieve a single entry by primary key.
     */
    public Optional<DiaryEntry> findById(Long id) {
        List<DiaryEntry> results = jdbc.query(
                "SELECT * FROM diary_entry WHERE id = ?",
                rowMapper, id);
        return results.stream().findFirst();
    }

    /**
     * Filter entries by semester.
     */
    public List<DiaryEntry> findBySemester(Semester semester) {
        return jdbc.query(
                "SELECT * FROM diary_entry WHERE semester = ? ORDER BY entry_date DESC",
                rowMapper, semester.name());
    }

    /**
     * Filter entries by a date range (inclusive).
     */
    public List<DiaryEntry> findByDateRange(LocalDate from, LocalDate to) {
        return jdbc.query(
                "SELECT * FROM diary_entry WHERE entry_date BETWEEN ? AND ? ORDER BY entry_date DESC",
                rowMapper, Date.valueOf(from), Date.valueOf(to));
    }

    /**
     * Filter entries by semester AND date range.
     */
    public List<DiaryEntry> findBySemesterAndDateRange(Semester semester, LocalDate from, LocalDate to) {
        return jdbc.query(
                """
                SELECT * FROM diary_entry
                WHERE semester = ? AND entry_date BETWEEN ? AND ?
                ORDER BY entry_date DESC
                """,
                rowMapper, semester.name(), Date.valueOf(from), Date.valueOf(to));
    }

    /**
     * Search entries where title contains the keyword (case-insensitive).
     */
    public List<DiaryEntry> findByTitleContaining(String keyword) {
        String pattern = "%" + keyword.toLowerCase() + "%";
        return jdbc.query(
                "SELECT * FROM diary_entry WHERE LOWER(title) LIKE ? ORDER BY entry_date DESC",
                rowMapper, pattern);
    }

    // ── UPDATE ───────────────────────────────────────────────────────────────

    /**
     * Update an existing diary entry. Throws DiaryException if not found.
     */
    public DiaryEntry update(DiaryEntry entry) {
        String sql = """
                UPDATE diary_entry
                SET entry_date = ?, semester = ?, title = ?, description = ?, future_tasks = ?
                WHERE id = ?
                """;
        int rows = jdbc.update(sql,
                Date.valueOf(entry.getEntryDate()),
                entry.getSemester().name(),
                entry.getTitle(),
                entry.getDescription(),
                entry.getFutureTasks(),
                entry.getId());

        if (rows == 0) {
            throw DiaryException.notFound(entry.getId());
        }
        return entry;
    }

    // ── DELETE ───────────────────────────────────────────────────────────────

    /**
     * Delete a diary entry by id. Throws DiaryException if not found.
     */
    public void deleteById(Long id) {
        int rows = jdbc.update("DELETE FROM diary_entry WHERE id = ?", id);
        if (rows == 0) {
            throw DiaryException.notFound(id);
        }
    }

    // ── COUNT ────────────────────────────────────────────────────────────────

    public long countAll() {
        Long count = jdbc.queryForObject("SELECT COUNT(*) FROM diary_entry", Long.class);
        return count != null ? count : 0L;
    }
}
