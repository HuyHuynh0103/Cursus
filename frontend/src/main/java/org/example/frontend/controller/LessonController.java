package org.example.frontend.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.example.frontend.model.request.LessonRequest;
import org.example.frontend.model.response.*;
import org.example.frontend.service.ChapterService;
import org.example.frontend.service.CourseService;
import org.example.frontend.service.LessonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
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

    @Autowired
    private CourseService courseService;

    @GetMapping(value = "/list")
    public String getAllLessons(
            Model model,
            @RequestParam Long chapterId,
            @RequestParam(required = false) Long courseId,
            @RequestParam(defaultValue = "1") Integer currentPage,
            @RequestParam(defaultValue = "10") Integer size,
            HttpSession session) {
        try {
            AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
            if (userLogin == null) {
                return "redirect:/login";
            }

            // Fetch chapter details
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

                // Process and format createdAt timestamp
                Long createdAtTimestamp = apiResponse.getPayload().getCreatedAt();
                if (createdAtTimestamp != null) {
                    LocalDateTime createdAt = LocalDateTime.ofInstant(Instant.ofEpochMilli(createdAtTimestamp), ZoneId.systemDefault());
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
                    apiResponse.getPayload().setCreatedAtDateTime(createdAt.format(formatter)); // Set formatted string
                }

                // Process and format updatedAt timestamp
                Long updatedAtTimestamp = apiResponse.getPayload().getUpdatedAt();
                if (updatedAtTimestamp != null) {
                    LocalDateTime updatedAt = LocalDateTime.ofInstant(Instant.ofEpochMilli(updatedAtTimestamp), ZoneId.systemDefault());
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
                    apiResponse.getPayload().setUpdatedAtDateTime(updatedAt.format(formatter)); // Set formatted string
                }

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
    public String createLesson(Model model,
                               @RequestParam("chapterId") Long chapterId,
                               HttpSession session) {
        try {
            AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
            if (userLogin == null) {
                return "redirect:/login";
            }

            // Tạo một Lesson mới và gán vào chapterId
            LessonResponse lessonResponse = new LessonResponse();
            lessonResponse.setLessonId(0L);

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
    public String updateLesson(Model model, @PathVariable ("lessonId") Long lessonId, HttpSession session) {
        AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
        if (userLogin == null) {
            return "redirect:/login";
        }

        ApiResponse<LessonResponse> apiResponse = lessonService.getLessonById(lessonId, userLogin.getAccessToken());
        if (apiResponse != null && apiResponse.getPayload() != null) {

            LessonResponse lessonResponse = apiResponse.getPayload();

            model.addAttribute("lesson", lessonResponse);
            model.addAttribute("isUpdate", true);
            model.addAttribute("chapterId", lessonResponse.getChapterId());
            return "lesson-update";
        }
        model.addAttribute("error", "Lesson not found.");
        return "error";
    }

    // Save or update lesson
    @PostMapping("/save")
    public String saveOrUpdateLesson(
            Model model,
            @Valid  @RequestParam("chapterId") Long chapterId,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @ModelAttribute LessonRequest lessonRequest,
            BindingResult bindingResult,
            HttpSession session) {
        try{
            AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
            if (userLogin == null) {
                return "redirect:/login";
            }

            ApiResponse apiResponse;
            lessonRequest.setFile(file);

            if (bindingResult.hasErrors()) {
                model.addAttribute("lesson", lessonRequest);
                model.addAttribute("isUpdate", lessonRequest.getLessonId() != null);
                return "lesson-update";
            }

            if (lessonRequest.getLessonId() != null) {
                apiResponse = lessonService.updateLesson(lessonRequest, userLogin.getAccessToken());
                model.addAttribute("isUpdate", true);
                if (apiResponse != null && "SUCCESS".equals(apiResponse.getStatus()) && apiResponse.getMetadata() == null) {
                    return "redirect:/lesson/list?chapterId=" + chapterId;
                }
                if (apiResponse != null) {
                    // Handle field errors returned in the metadata
                    Map<String, String> errors = apiResponse.getMetadata();
                    if (errors != null) {
                        model.addAttribute("errorTitle", errors.get("title"));
                        model.addAttribute("errorContent", errors.get("content"));
                        model.addAttribute("errorStatus", errors.get("status"));
                        model.addAttribute("errorDuration", errors.get("duration"));
                        model.addAttribute("isUpdate", true);
                        model.addAttribute("lesson", lessonRequest);
                    }
                    return "lesson-update";
                }
            } else {
                apiResponse = lessonService.createLesson(lessonRequest, userLogin.getAccessToken());
                model.addAttribute("isUpdate", false);
                //If create course success, redirect to List
                if (apiResponse != null && "SUCCESS".equals(apiResponse.getStatus()) && apiResponse.getMetadata() == null) {
                    return "redirect:/lesson/list?chapterId=" + chapterId;
                }
                if (apiResponse != null) {
                    // Handle field errors returned in the metadata
                    Map<String, String> errors = apiResponse.getMetadata();
                    if (errors != null) {
                        model.addAttribute("errorTitle", errors.get("title"));
                        model.addAttribute("errorContent", errors.get("content"));
                        model.addAttribute("errorStatus", errors.get("status"));
                        model.addAttribute("errorDuration", errors.get("duration"));
                        model.addAttribute("isUpdate", false);
                        model.addAttribute("lesson", lessonRequest);
                    }
                    return "lesson-update";
                }
            }
        } catch (Exception e) {
            model.addAttribute("lesson", lessonRequest);
            model.addAttribute("error", "Lỗi khi lưu lesson: " + e.getMessage());
            return "lesson-update";
        }
        return "redirect:/lesson/list?chapterId=" + chapterId;
    }

}
