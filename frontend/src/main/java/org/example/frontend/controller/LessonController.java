package org.example.frontend.controller;

import jakarta.servlet.http.HttpSession;
import org.example.frontend.model.request.LessonRequest;
import org.example.frontend.model.response.*;
import org.example.frontend.service.ChapterService;
import org.example.frontend.service.LessonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/lesson")
public class LessonController {
    @Autowired
    private LessonService lessonService;

    @Autowired
    private ChapterService chapterService;

    @GetMapping(value = "/list")
    public String getAllLessons(
            Model model,
            @RequestParam Long chapterId,
            @RequestParam(defaultValue = "1") Integer currentPage,
            @RequestParam(defaultValue = "10") Integer size,
            HttpSession session) {
        try {
            AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
            if (userLogin == null) {
                return "redirect:/login";
            }

            ApiResponse<ChapterResponse> chapterResponse = chapterService.fetchChapterDetails(chapterId, userLogin.getAccessToken());
            if (chapterResponse != null && chapterResponse.getPayload() != null) {
                model.addAttribute("chapter", chapterResponse.getPayload());
            }

            // Call service to get lessons by chapterId
            ApiResponse<List<LessonResponse>> apiResponse = lessonService.getLessonsByChapterId(chapterId, currentPage, size, userLogin.getAccessToken());

            System.out.println(apiResponse);

            List<LessonResponse> lessonList = new ArrayList<>();
            Map<String, Object> metadata = new HashMap<>();

            if (apiResponse != null) {
                lessonList = apiResponse.getPayload();
                metadata = apiResponse.getMetadata();
            }

            model.addAttribute("chapterId", chapterId);
            model.addAttribute("lessonList", lessonList);
            model.addAttribute("totalPages", metadata.get("totalPages"));
            model.addAttribute("totalElements", metadata.get("totalElements"));
            model.addAttribute("currentPage", currentPage);
            model.addAttribute("size", size);


//            // Add a new, empty Lesson object to avoid Thymeleaf errors
//            model.addAttribute("lesson", new LessonResponse());

            return "lesson-list";
        } catch (Exception ex) {
            ex.printStackTrace();
            return "error";
        }
    }


    //  Get lesson detail
    @GetMapping("/detail/{lessonId}")
    public String getLessonById(@PathVariable("lessonId") Long lessonId, Model model, HttpSession session) {
        try {
            AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
            if (userLogin == null) {
                return "redirect:/login";
            }

            ApiResponse<LessonResponse> apiResponse = lessonService.getLessonById(lessonId, userLogin.getAccessToken());
            if (apiResponse != null) {
                model.addAttribute("lesson", apiResponse.getPayload());
                model.addAttribute("chapterId", apiResponse.getPayload().getChapterId());  // Add chapterId to model

                return "lesson-detail";
            }

            return "error"; // Return error view if fetching account data fails
        } catch (Exception ex) {
            ex.printStackTrace();
            return "error";
        }
    }


    // Display lesson creation form
    @GetMapping("/create")
    public String createLesson(
                                Model model,
                                @RequestParam("chapterId") Long chapterId,
                                HttpSession session) {
        try {
            AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
            if (userLogin == null) {
                return "redirect:/login";
            }

            // Tạo một Lesson mới và gán vào chapterId
            LessonResponse lessonResponse = new LessonResponse();

            lessonResponse.setChapterId(chapterId);
            model.addAttribute("lesson", lessonResponse);
            model.addAttribute("isUpdate", false);
            model.addAttribute("chapterId", chapterId);
            return "lesson-update";
        } catch (Exception e) {
            e.printStackTrace();
            return "error";
        }
    }

    // Display lesson update form
    @GetMapping("/update/{lessonId}")
    public String updateLesson(Model model, @PathVariable Long lessonId, HttpSession session) {
        AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
        if (userLogin == null) {
            return "redirect:/login";
        }

        ApiResponse<LessonResponse> response = lessonService.getLessonById(lessonId, userLogin.getAccessToken());
        if (response != null && response.getPayload() != null) {
            model.addAttribute("lesson", response.getPayload());
            model.addAttribute("isUpdate", true);
            model.addAttribute("chapterId", response.getPayload().getChapterId());
            return "lesson-update";
        }
        model.addAttribute("error", "Lesson not found.");
        return "error";
    }

    // Save or update lesson
    @PostMapping("/save")
    public String saveOrUpdateLesson(
            @RequestParam("chapterId") Long chapterId,
            @ModelAttribute LessonRequest lessonRequest,
            BindingResult bindingResult,
            Model model,
            HttpSession session) {
        try{
            AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
            if (userLogin == null) {
                return "redirect:/login";
            }

            lessonRequest.setChapterId(chapterId);

            if (bindingResult.hasErrors()) {
                model.addAttribute("lesson", lessonRequest);
                model.addAttribute("isUpdate", lessonRequest.getLessonId() != null);
                return "lesson-update";
            }

            if (lessonRequest.getLessonId() != null) {
                lessonService.updateLesson(lessonRequest, userLogin.getAccessToken());
                model.addAttribute("isUpdate", true);
            } else {
                lessonService.saveLessonByChapterId(chapterId, lessonRequest, userLogin.getAccessToken());
                model.addAttribute("isUpdate", false);
            }

        } catch (Exception e) {
            model.addAttribute("lesson", lessonRequest);
            model.addAttribute("error", "Lỗi khi lưu lesson: " + e.getMessage());
            return "lesson-update";
        }

        return "redirect:/lesson/list?chapterId=" + chapterId;
    }



    @DeleteMapping("/delete/{lessonId}")
    public String deleteLesson(@PathVariable Long lessonId, @RequestParam("chapterId") Long chapterId, Model model, HttpSession session) {
        AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
        if (userLogin == null) {
            return "redirect:/login";
        }

        lessonService.deleteLesson(lessonId, userLogin.getAccessToken());
        return "redirect:/lesson/list?chapterId=" + chapterId;
    }
}
