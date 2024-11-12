package org.example.frontend.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.example.frontend.model.request.ChapterRequest;
import org.example.frontend.model.response.ApiResponse;
import org.example.frontend.model.response.AuthResponse;
import org.example.frontend.model.response.ChapterResponse;
import org.example.frontend.model.response.CourseResponse;
import org.example.frontend.service.ChapterService;
import org.example.frontend.service.CourseService;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/chapter")
public class ChapterController {
    @Autowired
    private ChapterService chapterService;

    @Autowired
    private CourseService courseService;

    @GetMapping(value = "/list")
    public String getAllChapters(
            Model model,
            @RequestParam Long courseId,
            @RequestParam(defaultValue = "1") Integer currentPage,
            @RequestParam(defaultValue = "10") Integer size,
            ChapterResponse chapterResponse,
            HttpSession session) {
        try {
            AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
            if (userLogin == null) {
                return "redirect:/login";
            }

            ApiResponse<CourseResponse> courseResponse = courseService.fetchCourseDetails(courseId, userLogin.getAccessToken());
            if (courseResponse != null && courseResponse.getPayload() != null) {
                model.addAttribute("course", courseResponse.getPayload());
            }

            // Call service to get chapters by courseId
            ApiResponse<List<ChapterResponse>> apiResponse = chapterService.getChaptersByCourseId(courseId, currentPage, size, userLogin.getAccessToken());

            System.out.println(apiResponse);

            List<ChapterResponse> chapterList = new ArrayList<>();
            Map<String, Object> metadata = new HashMap<>();

            if (apiResponse != null) {
                chapterList = apiResponse.getPayload();
                metadata = apiResponse.getMetadata();
            }

            model.addAttribute("courseId", courseId);
            model.addAttribute("chapterList", chapterList);
            model.addAttribute("totalPages", metadata.get("totalPages"));
            model.addAttribute("totalElements", metadata.get("totalElements"));
            model.addAttribute("currentPage", currentPage);
            model.addAttribute("size", size);

            // Format timestamps in chapterList
            if (chapterList != null) {
                for (ChapterResponse chapter : chapterList) {
                    // Format createdAt timestamp
                    Long created = chapter.getCreatedAt();
                    if (created != null) {
                        LocalDateTime createdAt = LocalDateTime.ofInstant(Instant.ofEpochMilli(created), ZoneId.systemDefault());
                        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
                        chapter.setCreatedAtDateTime(createdAt.format(formatter)); // Set formatted string
                    }

                    // Format updatedAt timestamp
                    Long updated = chapter.getUpdatedAt();
                    if (updated != null) {
                        LocalDateTime updatedAt = LocalDateTime.ofInstant(Instant.ofEpochMilli(updated), ZoneId.systemDefault());
                        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
                        chapter.setUpdatedAtDateTime(updatedAt.format(formatter)); // Set formatted string
                    }
                }
            }

            return "chapter-list";
        } catch (Exception ex) {
            ex.printStackTrace();
            return "error";
        }
    }

    //  Get chapter detail
    @GetMapping("/detail/{chapterId}")
    public String getChapterById(@PathVariable("chapterId") Long chapterId, Model model, HttpSession session) {
        try {
            AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
            if (userLogin == null) {
                return "redirect:/login";
            }

            ApiResponse<ChapterResponse> apiResponse = chapterService.getChapterById(chapterId, userLogin.getAccessToken());
            if (apiResponse != null) {

                model.addAttribute("chapter", apiResponse.getPayload());
                model.addAttribute("courseId", apiResponse.getPayload().getCourseId());  // Add courseId to model

                return "chapter-detail";
            }

            return "error"; // Return error view if fetching account data fails
        } catch (Exception ex) {
            ex.printStackTrace();
            return "error";
        }
    }

    @GetMapping("/create")
    public String createChapter(Model model,
                                @RequestParam("courseId") Long courseId,
                                HttpSession session) {
        try {
            AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
            if (userLogin == null) {
                return "redirect:/login";
            }

            // Tạo một Chapter mới và gán courseId
            ChapterResponse chapterResponse = new ChapterResponse();
            chapterResponse.setChapterId(0L);

            chapterResponse.setCourseId(courseId);
            model.addAttribute("chapter", chapterResponse);
            model.addAttribute("isUpdate", false);  // Đánh dấu là thêm mới, không phải cập nhật
            model.addAttribute("courseId", courseId);
            return "chapter-update";
        } catch (Exception e) {
            e.printStackTrace();
            return "error";
        }
    }

    // Display chapter update form
    @GetMapping("/update/{chapterId}")
    public String updateChapter(Model model, @PathVariable Long chapterId, HttpSession session, ChapterResponse chapterResponse) {
        AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
        if (userLogin == null) {
            return "redirect:/login";
        }

        try {
            ApiResponse<ChapterResponse> response = chapterService.getChapterById(chapterId, userLogin.getAccessToken());
            if (response != null && response.getPayload() != null) {
                model.addAttribute("chapter", response.getPayload());
                model.addAttribute("isUpdate", true);
                model.addAttribute("courseId", response.getPayload().getCourseId());
                return "chapter-update";
            }
            model.addAttribute("error", "Chapter not found.");
            return "error";
        } catch (Exception e) {
            model.addAttribute("error", "Error fetching chapter details: " + e.getMessage());
            return "error";
        }
    }


    @PostMapping("/save")
    public String saveOrUpdateChapter(
            @RequestParam("courseId") Long courseId,
            @Valid @ModelAttribute ChapterRequest chapterRequest,
            BindingResult bindingResult,
            Model model,
            HttpSession session) {

        AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
        if (userLogin == null) {
            return "redirect:/login";
        }
        try {
            chapterRequest.setCourseId(courseId);  // Gán courseId vào chapterRequest
            ApiResponse apiResponse = new ApiResponse();

            if (chapterRequest.getChapterId() != null) {
                // If chapterId is not null, update chapter
                apiResponse = chapterService.updateChapter(chapterRequest, userLogin.getAccessToken());
                model.addAttribute("isUpdate", true);
                //If create course success, redirect to List
                if (apiResponse != null && "SUCCESS".equals(apiResponse.getStatus()) && apiResponse.getMetadata() == null) {
                    return "redirect:/chapter/list?courseId=" + courseId;
                } else if (apiResponse != null) {
                    // Handle field errors returned in the metadata
                    Map<String, String> errors = apiResponse.getMetadata();
                    if (errors != null) {
                        model.addAttribute("errorTitle", errors.get("title"));
                        model.addAttribute("errorDescription", errors.get("description"));
                        model.addAttribute("errorStatus", errors.get("status"));
                        model.addAttribute("isUpdate", true);
                        model.addAttribute("chapter", chapterRequest);
                    }
                    return "chapter-update";
                }
            } else {
                apiResponse = chapterService.saveChapterByCourseId(courseId, chapterRequest, userLogin.getAccessToken());
                //If create course success, redirect to List
                if (apiResponse != null && "SUCCESS".equals(apiResponse.getStatus()) && apiResponse.getMetadata() == null) {
                    return "redirect:/chapter/list?courseId=" + courseId;
                }
                if (apiResponse != null) {
                    // Handle field errors returned in the metadata
                    Map<String, String> errors = apiResponse.getMetadata();
                    if (errors != null) {
                        model.addAttribute("errorTitle", errors.get("title"));
                        model.addAttribute("errorDescription", errors.get("description"));
                        model.addAttribute("errorStatus", errors.get("status"));
                        model.addAttribute("isUpdate", false);
                        model.addAttribute("chapter", chapterRequest);
                    }
                    return "chapter-update";
                }
            }

        } catch (Exception e) {
            model.addAttribute("chapter", chapterRequest);
            model.addAttribute("error", "Lỗi khi lưu chapter: " + e.getMessage());
            return "chapter-update";


        }
        return "redirect:/chapter/list?courseId=" + courseId;
    }
}