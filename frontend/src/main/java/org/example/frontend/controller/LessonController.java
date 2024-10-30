package org.example.frontend.controller;

import org.example.frontend.model.request.LessonRequest;
import org.example.frontend.model.response.ApiResponse;
import org.example.frontend.model.response.LessonResponse;
import org.example.frontend.service.LessonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/lesson")
public class LessonController {
    @Autowired
    private LessonService lessonService;

    @GetMapping
    public String getAllLessons(
            @RequestParam(defaultValue = "0") int currentPage,
            @RequestParam(defaultValue = "10") int size,
            Model model) {
        try {
            ApiResponse<List<LessonResponse>> response = lessonService.getAllLessons(currentPage, size);
            model.addAttribute("lessons", response.getPayload());
        } catch (Exception e) {
            model.addAttribute("error", "Error retrieving lessons: " + e.getMessage());
        }
        return "lesson-list";
    }

    @GetMapping("/{id}")
    public String getLessonById(@PathVariable Long id, Model model) {
        try {
            ApiResponse<LessonResponse> response = lessonService.getLessonById(id);
            model.addAttribute("lesson", response.getPayload());
            model.addAttribute("isUpdate", true);
        } catch (Exception e) {
            model.addAttribute("error", "Error retrieving lesson: " + e.getMessage());
        }
        return "lesson-update";
    }

//    // Cũng không cần lắm, viết cho đủ vậy thôi à
//    @GetMapping("/create")
//    public String createLesson(Model model) {
//        model.addAttribute("lesson", new LessonResponse());
//        model.addAttribute("isUpdate", false);
//        return "lesson-update";
//    }

    @PostMapping
    public String saveOrUpdateLesson(@ModelAttribute LessonRequest lessonRequest, @RequestParam(required = false) Long id, Model model) {
        try {
            if (id != null) {
                lessonService.updateLesson(id, lessonRequest);
            } else {
                lessonService.createLesson(lessonRequest);
            }
        } catch (Exception e) {
            model.addAttribute("error", "Error saving lesson: " + e.getMessage());
            return "lesson-update";
        }
        return "redirect:/lesson";
    }

    @DeleteMapping("/{id}")
    public String deleteLesson(@PathVariable Long id, Model model) {
        try {
            lessonService.deleteLesson(id);
            return "redirect:/lesson";
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "Error deleting lesson: " + e.getMessage());
            return "error";
        }
    }
}
