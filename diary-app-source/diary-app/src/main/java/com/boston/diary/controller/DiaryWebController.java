package com.boston.diary.controller;

import com.boston.diary.enums.Semester;
import com.boston.diary.exception.DiaryException;
import com.boston.diary.model.DiaryEntry;
import com.boston.diary.service.DiaryService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

/**
 * MVC Controller serving Thymeleaf HTML pages.
 */
@Controller
public class DiaryWebController {

    private final DiaryService diaryService;

    public DiaryWebController(DiaryService diaryService) {
        this.diaryService = diaryService;
    }

    // ── INDEX / DASHBOARD ─────────────────────────────────────────────────────

    @GetMapping("/")
    public String index(Model model) {
        List<DiaryEntry> recent = diaryService.getRecentEntries(5);
        model.addAttribute("recentEntries", recent);
        model.addAttribute("semesterSummary", diaryService.getSemesterSummary());
        model.addAttribute("totalEntries", diaryService.getTotalEntryCount());
        model.addAttribute("semesters", Semester.values());
        return "index";
    }

    // ── LIST / SEARCH ─────────────────────────────────────────────────────────

    @GetMapping("/entries")
    public String listEntries(
            @RequestParam(required = false) String semester,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) String keyword,
            Model model) {

        List<DiaryEntry> entries;

        try {
            if (keyword != null && !keyword.isBlank()) {
                entries = diaryService.searchByTitle(keyword);
            } else {
                entries = diaryService.filterEntries(semester, from, to);
            }
        } catch (Exception ex) {
            model.addAttribute("error", ex.getMessage());
            entries = diaryService.getAllEntries();
        }

        model.addAttribute("entries", entries);
        model.addAttribute("semesters", Semester.values());
        model.addAttribute("selectedSemester", semester);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        model.addAttribute("keyword", keyword);
        return "entries";
    }

    // ── VIEW DETAIL ───────────────────────────────────────────────────────────

    @GetMapping("/entries/{id}")
    public String viewEntry(@PathVariable Long id, Model model) {
        try {
            DiaryEntry entry = diaryService.getEntryById(id);
            model.addAttribute("entry", entry);
        } catch (DiaryException ex) {
            model.addAttribute("error", ex.getMessage());
            return "error";
        }
        return "view";
    }

    // ── CREATE ────────────────────────────────────────────────────────────────

    @GetMapping("/entries/new")
    public String showCreateForm(Model model) {
        model.addAttribute("entry", new DiaryEntry());
        model.addAttribute("semesters", Semester.values());
        model.addAttribute("today", LocalDate.now());
        return "create";
    }

    @PostMapping("/entries")
    public String createEntry(
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam String semester,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate entryDate,
            @RequestParam(required = false) String futureTasks,
            Model model,
            RedirectAttributes redirectAttributes) {

        // Server-side validation
        if (title == null || title.isBlank()) {
            return returnCreateError(model, "Title is required.", semester, entryDate, title, description, futureTasks);
        }
        if (title.length() > 200) {
            return returnCreateError(model, "Title must not exceed 200 characters.", semester, entryDate, title, description, futureTasks);
        }
        if (description == null || description.isBlank()) {
            return returnCreateError(model, "Description is required.", semester, entryDate, title, description, futureTasks);
        }

        try {
            DiaryEntry entry = new DiaryEntry();
            entry.setTitle(title.trim());
            entry.setDescription(description.trim());
            entry.setSemester(Semester.fromName(semester));
            entry.setEntryDate(entryDate);
            entry.setFutureTasks(futureTasks != null ? futureTasks.trim() : "");
            diaryService.createEntry(entry);
            redirectAttributes.addFlashAttribute("success", "Entry created successfully!");
            return "redirect:/entries";
        } catch (Exception ex) {
            return returnCreateError(model, ex.getMessage(), semester, entryDate, title, description, futureTasks);
        }
    }

    // ── EDIT ─────────────────────────────────────────────────────────────────

    @GetMapping("/entries/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        try {
            DiaryEntry entry = diaryService.getEntryById(id);
            model.addAttribute("entry", entry);
            model.addAttribute("semesters", Semester.values());
        } catch (DiaryException ex) {
            model.addAttribute("error", ex.getMessage());
            return "error";
        }
        return "edit";
    }

    @PostMapping("/entries/{id}/update")
    public String updateEntry(
            @PathVariable Long id,
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam String semester,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate entryDate,
            @RequestParam(required = false) String futureTasks,
            Model model,
            RedirectAttributes redirectAttributes) {

        // Server-side validation
        if (title == null || title.isBlank()) {
            model.addAttribute("error", "Title is required.");
            model.addAttribute("semesters", Semester.values());
            return "edit";
        }
        if (description == null || description.isBlank()) {
            model.addAttribute("error", "Description is required.");
            model.addAttribute("semesters", Semester.values());
            return "edit";
        }

        try {
            DiaryEntry entry = new DiaryEntry();
            entry.setId(id);
            entry.setTitle(title.trim());
            entry.setDescription(description.trim());
            entry.setSemester(Semester.fromName(semester));
            entry.setEntryDate(entryDate);
            entry.setFutureTasks(futureTasks != null ? futureTasks.trim() : "");
            diaryService.updateEntry(entry);
            redirectAttributes.addFlashAttribute("success", "Entry updated successfully!");
            return "redirect:/entries/" + id;
        } catch (Exception ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("semesters", Semester.values());
            return "edit";
        }
    }

    // ── DELETE CONFIRMATION ───────────────────────────────────────────────────

    @GetMapping("/entries/{id}/delete")
    public String showDeleteConfirmation(@PathVariable Long id, Model model) {
        try {
            DiaryEntry entry = diaryService.getEntryById(id);
            model.addAttribute("entry", entry);
        } catch (DiaryException ex) {
            model.addAttribute("error", ex.getMessage());
            return "error";
        }
        return "delete";
    }

    @PostMapping("/entries/{id}/delete")
    public String deleteEntry(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            diaryService.deleteEntry(id);
            redirectAttributes.addFlashAttribute("success", "Entry deleted successfully.");
        } catch (DiaryException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/entries";
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private String returnCreateError(Model model, String errorMsg, String semester,
                                     LocalDate entryDate, String title, String description, String futureTasks) {
        model.addAttribute("error", errorMsg);
        model.addAttribute("semesters", Semester.values());
        model.addAttribute("selectedSemester", semester);
        model.addAttribute("entryDate", entryDate);
        model.addAttribute("title", title);
        model.addAttribute("description", description);
        model.addAttribute("futureTasks", futureTasks);
        return "create";
    }
}
