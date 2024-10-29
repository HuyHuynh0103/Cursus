package org.example.frontend.controller;

import org.example.frontend.model.request.ChapterRequest;
import org.example.frontend.model.response.ApiResponse;
import org.example.frontend.model.response.ChapterResponse;
import org.example.frontend.service.ChapterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/chapter")
public class ChapterController {
    @Autowired
    private ChapterService chapterService;

    @GetMapping
    public String getAllChapters(
            @RequestParam(defaultValue = "0") int currentPage,
            @RequestParam(defaultValue = "10") int size,
            Model model) {
        try {
            ApiResponse<List<ChapterResponse>> response = chapterService.getAllChapters(currentPage, size);
            model.addAttribute("chapters", response.getPayload());
        } catch (Exception e) {
            model.addAttribute("error", "Error retrieving chapters: " + e.getMessage());
        }
        return "chapter-list";
    }

    @GetMapping("/{id}")
    public String getChapterById(@PathVariable Long id, Model model) {
        try {
            ApiResponse<ChapterResponse> response = chapterService.getChapterById(id);
            model.addAttribute("chapter", response.getPayload());
            model.addAttribute("isUpdate", true);
        } catch (Exception e) {
            model.addAttribute("error", "Error retrieving chapter: " + e.getMessage());
        }
        return "chapter-update";
    }

//    // Cũng không cần lắm, viết cho đủ vậy thôi à
//    @GetMapping("/create")
//    public String createChapter(Model model) {
//        model.addAttribute("chapter", new ChapterResponse());
//        model.addAttribute("isUpdate", false);
//        return "chapter-update";
//    }

    @PostMapping
    public String saveOrUpdateChapter(@ModelAttribute ChapterRequest chapterRequest, @RequestParam(required = false) Long id, Model model) {
        try {
            if (id != null) {
                chapterService.updateChapter(id, chapterRequest);
            } else {
                chapterService.createChapter(chapterRequest);
            }
        } catch (Exception e) {
            model.addAttribute("error", "Error saving chapter: " + e.getMessage());
            return "chapter-update";
        }
        return "redirect:/chapter";
    }

    @DeleteMapping("/{id}")
    public String deleteChapter(@PathVariable Long id, Model model) {
        try {
            chapterService.deleteChapter(id);
            return "redirect:/chapter";
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "Error deleting chapter: " + e.getMessage());
            return "error";
        }
    }
}
