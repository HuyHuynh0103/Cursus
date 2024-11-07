package org.example.frontend.controller;


import jakarta.servlet.http.HttpSession;
import org.example.frontend.model.request.CourseRequest;
import org.example.frontend.model.response.*;
import org.example.frontend.service.CategoryService;
import org.example.frontend.service.CourseService;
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
import java.util.*;

@Controller
@RequestMapping(value = "/course")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private CategoryService categoryService;
    @GetMapping("/list")
    public String getAllCourse(Model model, @RequestParam(required = false, defaultValue = "1") Integer currentPage,
                                            @RequestParam(required = false, defaultValue = "5") Integer pageSize,
                                            HttpSession session) {
        try {
            AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
            if (userLogin == null) {
                return "redirect:/login";
            }

            ApiResponse<List<CourseResponse>> apiResponse = courseService.getAllCoursesByAccount(currentPage, pageSize, userLogin.getAccessToken());

            System.out.println(apiResponse);

            List<CourseResponse> courseList = new ArrayList<>();
            Map<String, Object> metadata = new HashMap<>();

            if (apiResponse != null) {
                courseList = apiResponse.getPayload();
                metadata = apiResponse.getMetadata();
            }

            model.addAttribute("courseList", courseList);
            model.addAttribute("totalPages", metadata.get("totalPages"));
            model.addAttribute("totalElements", metadata.get("totalElements"));
            model.addAttribute("currentPage", currentPage);
            model.addAttribute("size", pageSize);

            return "course-list";
        } catch (Exception ex) {
            ex.printStackTrace();
            return "error";
        }
    }

//  Get course detail
    @GetMapping("/detail/{courseId}")
    public String getCourseById(@PathVariable("courseId") Long id, Model model, HttpSession session) {
        try {
            AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
            if (userLogin == null) {
                return "redirect:/login";
            }

            ApiResponse<CourseResponse> apiResponse = courseService.getCourseById(id, userLogin.getAccessToken());
            if (apiResponse != null) {
                CourseResponse courseResponse = apiResponse.getPayload();
                if (courseResponse != null) {

                    Long createdAtTimestamp = courseResponse.getCreatedAt();
                    LocalDateTime createAt = LocalDateTime.ofInstant(Instant.ofEpochMilli(createdAtTimestamp), ZoneId.systemDefault());
                    // Format LocalDateTime to String
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
                    courseResponse.setCreatedAtDateTime(createAt.format(formatter)); // Set formatted string

                    Long updatedAtTimestamp = courseResponse.getUpdatedAt();
                    LocalDateTime updateAt = LocalDateTime.ofInstant(Instant.ofEpochMilli(updatedAtTimestamp), ZoneId.systemDefault());
                    // Format LocalDateTime to String
                    courseResponse.setUpdatedAtDateTime(updateAt.format(formatter)); // Set formatted string
                }



                model.addAttribute("course", courseResponse);
                return "course-detail";
            }

            return "error"; // Return error view if fetching account data fails
        } catch (Exception ex) {
            ex.printStackTrace();
            return "error";
        }
    }

//  Adding new course
    @GetMapping("/add")
    public String addCourse(Model model, HttpSession session) {
        AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
        if (userLogin == null) {
            return "redirect:/login";
        }
        CourseResponse courseResponse = new CourseResponse();
        courseResponse.setCourseId(0L);
        List<CategoryResponse> categories = new ArrayList<>();
        ApiResponse<List<CategoryResponse>> categoryResponse = categoryService.getAll(userLogin.getAccessToken());
        if (categoryResponse != null) {
            categories = categoryResponse.getPayload();
        }
        Set<Long> selectedCategoryIdSet = new HashSet<>();
        selectedCategoryIdSet.add(0L);
        model.addAttribute("selectedCategoryIdSet", selectedCategoryIdSet);
        model.addAttribute("course",courseResponse);
        model.addAttribute("isUpdate", false);
        model.addAttribute("categories", categories);
        return "course-update";
    }
//    Update course
    @GetMapping("/update/{courseId}")
    public String updateCourse(@PathVariable("courseId") Long id, Model model, HttpSession session) {
        try {
            AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
            if (userLogin == null) {
                return "redirect:/login";
            }

            List<CategoryResponse> categories = new ArrayList<>();
            ApiResponse<List<CategoryResponse>> categoryResponse = categoryService.getAll(userLogin.getAccessToken());
            if (categoryResponse != null) {
                categories = categoryResponse.getPayload();
            }
            ApiResponse<CourseResponse> apiResponse = courseService.getCourseById(id, userLogin.getAccessToken());
            if (apiResponse != null) {
                CourseResponse course = apiResponse.getPayload();
                model.addAttribute("course", course);
                model.addAttribute("isUpdate", true);
                model.addAttribute("categories", categories);

                // Create a list of selected category IDs for easier access in the template
                Set<CategoryResponse> selectedCategoryIds = course.getCategories();
                Set<Long> selectedCategoryIdSet = new HashSet<>();
                for (CategoryResponse selected : selectedCategoryIds) {
                    selectedCategoryIdSet.add(selected.getCategoryId());
                }
                model.addAttribute("selectedCategoryIdSet", selectedCategoryIdSet);
                return "course-update";
            }

            return "error"; // Return error view if fetching account data fails
        } catch (Exception ex) {
            ex.printStackTrace();
            return "error";
        }
    }


    @PostMapping("/save")
    public String addCourse(@ModelAttribute("course") CourseRequest course,
                            BindingResult bindingResult,
                            Model model, HttpSession session,
                            @RequestParam(value = "file", required = false) MultipartFile file) {
        try
        {
            AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
            if (userLogin == null) {
                return "redirect:/login";
            }

            course.setFile(file);
            ApiResponse apiResponse = courseService.addCourse(course, userLogin.getAccessToken());
            if (apiResponse != null && apiResponse.getStatus().equals("SUCCESS"))
            {
                return "redirect:/course/list";
            }
            return "error";
        }catch (Exception ex)
        {
            ex.printStackTrace();
            return "error";
        }
    }

    @PostMapping("/update/{courseId}")
    public String updateCourse(@PathVariable Long courseId, @ModelAttribute CourseRequest courseRequest, BindingResult bindingResult, Model model, HttpSession session) {
        try
        {
            AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
            if (userLogin == null) {
                return "redirect:/login";
            }

            if (bindingResult.hasErrors()) {
                return "course-update"; // Return to the form if there are validation errors
            }
            courseRequest.setCourseId(courseRequest.getCourseId());
            ApiResponse apiResponse = courseService.updateCourse(courseRequest, userLogin.getAccessToken());
            if (apiResponse != null && apiResponse.getStatus().equals("SUCCESS"))
            {
                return "redirect:/course/list";
            }
            return "error";
        }catch (Exception ex)
        {
            ex.printStackTrace();
            return "error";
        }
    }


}

