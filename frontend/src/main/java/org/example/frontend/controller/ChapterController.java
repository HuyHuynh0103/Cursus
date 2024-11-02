package org.example.frontend.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.example.frontend.model.request.ChapterRequest;
import org.example.frontend.model.response.ApiResponse;
import org.example.frontend.model.response.AuthResponse;
import org.example.frontend.model.response.ChapterResponse;
import org.example.frontend.service.ChapterService;
import org.jetbrains.annotations.NotNull;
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
@RequestMapping("/chapter")
public class ChapterController {
    @Autowired
    private ChapterService chapterService;

    @GetMapping(value = "/list")
    public String getAllChapters(
            Model model,
            @RequestParam("courseId") Long courseId,
            @RequestParam(required = false, defaultValue = "1") Integer currentPage,
            @RequestParam(required = false, defaultValue = "10") Integer size,
            HttpSession session) {
        try {
            AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
            if (userLogin == null) {
                return "redirect:/login";
            }

            // Call service to get chapters by courseId
            ApiResponse<List<ChapterResponse>> response = chapterService.getChaptersByCourseId(courseId, currentPage, size, userLogin.getAccessToken());

            List<ChapterResponse> chapterList = new ArrayList<>();
            Map<String, Object> metadata = new HashMap<>();

            if (response != null) {
                chapterList = response.getPayload();
                metadata = response.getMetadata();
            }

            model.addAttribute("chapterList", chapterList);
            model.addAttribute("totalPages", metadata.get("totalPages"));
            model.addAttribute("totalElements", metadata.get("totalElements"));
            model.addAttribute("currentPage", currentPage);
            model.addAttribute("size", size);
            model.addAttribute("courseId", courseId);

            // Add a new, empty Chapter object to avoid Thymeleaf errors
            model.addAttribute("chapter", new ChapterResponse());

            return "chapter-list";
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

    @GetMapping("/update/{chapterId}")
    public String updateChapter(Model model, @PathVariable Long chapterId, HttpSession session) {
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
            @ModelAttribute ChapterRequest chapterRequest,
            BindingResult bindingResult,
            Model model,
            HttpSession session) {
        try {
            AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
            if (userLogin == null) {
                return "redirect:/login";
            }

            chapterRequest.setCourseId(courseId);  // Gán courseId vào chapterRequest

            if (bindingResult.hasErrors()) {
                model.addAttribute("chapter", chapterRequest);
                model.addAttribute("isUpdate", chapterRequest.getChapterId() != null);
                return "chapter-update";
            }

            if (chapterRequest.getChapterId() != null) {
                chapterService.updateChapter(chapterRequest, userLogin.getAccessToken());
                model.addAttribute("isUpdate", true);
            } else {
                chapterService.saveChapterByCourseId(courseId, chapterRequest, userLogin.getAccessToken());
                model.addAttribute("isUpdate", false);
            }

        } catch (Exception e) {
            model.addAttribute("chapter", chapterRequest);
            model.addAttribute("error", "Lỗi khi lưu chapter: " + e.getMessage());
            return "chapter-update";
        }

        return "redirect:/chapter/list?courseId=" + courseId;
    }





//    @GetMapping("/create")
//    public String createChapter(Model model,
//                                @RequestParam("courseId") Long courseId) {
//        ChapterResponse chapterResponse = new ChapterResponse();
//        chapterResponse.setChapterId(0L);
//        chapterResponse.setCourseId(courseId);
//        model.addAttribute("chapter", chapterResponse);
//        model.addAttribute("isUpdate", false);
//        return "chapter-update";
//    }

//    @GetMapping("/update/{chapterId}")
//    public String updateChapter(Model model,
//                                @PathVariable("chapterId") Long chapterId,
//                                HttpSession session) {
//        try {
//            AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
//            if (userLogin == null) {
//                return "redirect:/login";
//            }
//            ApiResponse<ChapterResponse> apiResponse = chapterService.getChapterById(chapterId, userLogin.getAccessToken());
//            if (apiResponse != null) {
//                model.addAttribute("chapter", apiResponse.getPayload());
//                model.addAttribute("isUpdate", true);
//                model.addAttribute("courseId", apiResponse.getPayload().getCourseId());
//                return "chapter-update";
//            }
//
//            return "error"; // Return error view if fetching account data fails
//
//        } catch (Exception e) {
//            e.printStackTrace();
//            return "error";
//        }
//    }

//    // Save or update chapter with authorization
//    @PostMapping("/save")
//    public String saveOrUpdateChapter(
//            Model model,
//            @ModelAttribute ChapterRequest chapterRequest,
//            BindingResult bindingResult,
//            HttpSession session) {
//        try {
//            AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
//            if (userLogin == null) {
//                return "redirect:/login";
//            }
//            chapterRequest.setCourseId(chapterRequest.getCourseId());
//
//            if (bindingResult.hasErrors()) {
//                return "account-update"; // Return to the form if there are validation errors
//            }
//
//            if (chapterRequest.getChapterId() != null && chapterRequest.getChapterId() > 0) {
//                chapterService.updateChapter(chapterRequest, userLogin.getAccessToken());
//                model.addAttribute("isUpdate", true);
//            } else {
//                chapterService.createChapter(chapterRequest, userLogin.getAccessToken());
//                model.addAttribute("isUpdate", false);
//            }
//        } catch (Exception e) {
//            model.addAttribute("error", "Error saving chapter: " + e.getMessage());
//            return "chapter-update";
//        }
//        return "redirect:/chapter/list?courseId=" + chapterRequest.getCourseId();
////        return "redirect:/chapter/list?courseId= + courseId";
//    }

    @PostMapping("/delete")
    public String deleteChapter(@RequestParam Long chapterId, HttpSession session) {
        try {
            AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
            if (userLogin == null) {
                return "redirect:/login";
            }
            chapterService.deleteChapter(chapterId, userLogin.getAccessToken());
            return "redirect:/chapter/list";
        } catch (Exception e) {
            return "error";
        }
    }
}
