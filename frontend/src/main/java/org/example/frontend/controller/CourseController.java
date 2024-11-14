package org.example.frontend.controller;


import com.cloudinary.provisioning.Account;
import jakarta.servlet.http.HttpSession;
import org.example.frontend.handler.AccountBlockedException;
import org.example.frontend.model.request.CourseRequest;
import org.example.frontend.model.response.*;
import org.example.frontend.service.AccountService;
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


    @Autowired
    private AccountService accountService;  // Assuming you have an AccountService to fetch account status

    @GetMapping("/list")
    public String getAllCourse(Model model,
                               @RequestParam(required = false, defaultValue = "1") Integer currentPage,
                               @RequestParam(required = false, defaultValue = "5") Integer pageSize,
                               HttpSession session) {
        try {
            // Retrieve the logged-in user from the session
            AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");

            // Check if the user is not logged in
            if (userLogin == null) {
                return "redirect:/login";
            }

            // Proceed with course retrieval if the account is not blocked
            ApiResponse<List<CourseResponse>> apiResponse = courseService.getAllCoursesByAccount(currentPage, pageSize, userLogin.getAccessToken());

            if (apiResponse == null) {
                throw new AccountBlockedException("Your account has been blocked.");
            }

            System.out.println(apiResponse);

            List<CourseResponse> courseList = new ArrayList<>();
            Map<String, Object> metadata = new HashMap<>();

            // Process the API response
            if (apiResponse != null) {
                courseList = apiResponse.getPayload();
                metadata = apiResponse.getMetadata();
            }

            model.addAttribute("courseList", courseList);
            model.addAttribute("totalPages", metadata.get("totalPages"));
            model.addAttribute("totalElements", metadata.get("totalElements"));
            model.addAttribute("currentPage", currentPage);
            model.addAttribute("size", pageSize);

            return "course-list";  // Return the course list view

        } catch (AccountBlockedException ex) {
            // Handle the exception (optional, as it will be caught by @ControllerAdvice)
            ex.printStackTrace();
            return "access-banned";  // You can directly return a specific view here if needed
        } catch (Exception ex) {
            // Generic exception handling for other errors
            ex.printStackTrace();
            return "error";  // Return a general error page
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

        // Get all categories
        List<CategoryResponse> categories = new ArrayList<>();
        ApiResponse<List<CategoryResponse>> categoryResponse = categoryService.getAll(userLogin.getAccessToken());
        if (categoryResponse != null) {
            categories = categoryResponse.getPayload();
        }
        model.addAttribute("categories", categories);

        Set<Long> selectedCategoryIdSet = new HashSet<>();
        selectedCategoryIdSet.add(0L);
        model.addAttribute("selectedCategoryIdSet", selectedCategoryIdSet);
        model.addAttribute("course",courseResponse);
        model.addAttribute("isUpdate", false);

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
                            Model model, HttpSession session,
                            @RequestParam(value = "file", required = false) MultipartFile file) {

        AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
        if (userLogin == null) {
            return "redirect:/login";
        }
        List<CategoryResponse> categories = new ArrayList<>();
        ApiResponse<List<CategoryResponse>> categoryResponse = categoryService.getAll(userLogin.getAccessToken());
        if (categoryResponse != null) {
            categories = categoryResponse.getPayload();
        }

        course.setFile(file);
        ApiResponse apiResponse = courseService.addCourse(course, userLogin.getAccessToken());

        //If create course success, redirect to List
        if (apiResponse != null && "SUCCESS".equals(apiResponse.getStatus()) && apiResponse.getMetadata() == null)
        {
            return "redirect:/course/list";
        } else if (apiResponse != null) {

            // Handle field errors returned in the metadata
            Map<String, String> errors = apiResponse.getMetadata();
            if (errors != null) {
                model.addAttribute("errorName", errors.get("name"));
                model.addAttribute("errordDesc", errors.get("description"));
                model.addAttribute("errorSummary", errors.get("summary"));
                model.addAttribute("errorTotalDuration", errors.get("totalDuration"));
                model.addAttribute("errorPrice", errors.get("price"));
                model.addAttribute("errorCategories", errors.get("categoryIds"));
            }

            //Set selected categories
            Set<Long> selectedCategoryIdSet = new HashSet<>();
            if(course.getCategoryIds() != null){
                for (Long selected : course.getCategoryIds()) {
                    selectedCategoryIdSet.add(selected);
                }
            }else {
                selectedCategoryIdSet.add(0L);
            }

            model.addAttribute("categories", categories);
            model.addAttribute("selectedCategoryIdSet", selectedCategoryIdSet);
            model.addAttribute("course", course);
            model.addAttribute("isUpdate", false);
            return "course-update";
        }else{
            model.addAttribute("course", course);
            model.addAttribute("isUpdate", false);
            model.addAttribute("errorMessage", "An unexpected error occurred. Please try again.");
            return "course-update";
        }
    }

    @PostMapping("/update/{courseId}")
    public String updateCourse(@PathVariable Long courseId,
                               @ModelAttribute("course") CourseRequest courseRequest,
                               Model model, HttpSession session,
                               @RequestParam(value = "file", required = false) MultipartFile file) {
        try
        {
            AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
            if (userLogin == null) {
                return "redirect:/login";
            }
            courseRequest.setFile(file);
            courseRequest.setCourseId(courseRequest.getCourseId());
            List<CategoryResponse> categories = new ArrayList<>();
            ApiResponse<List<CategoryResponse>> categoryResponse = categoryService.getAll(userLogin.getAccessToken());
            if (categoryResponse != null) {
                categories = categoryResponse.getPayload();
            }


            ApiResponse apiResponse = courseService.updateCourse(courseRequest, userLogin.getAccessToken());


            if (apiResponse != null && "SUCCESS".equals(apiResponse.getStatus()) && apiResponse.getMetadata() == null)
            {
                return "redirect:/course/list";
            } else if (apiResponse != null) {
                // Handle field errors returned in the metadata
                Map<String, String> errors = apiResponse.getMetadata();
                if (errors != null) {
                    model.addAttribute("errorName", errors.get("name"));
                    model.addAttribute("errordDesc", errors.get("description"));
                    model.addAttribute("errorSummary", errors.get("summary"));
                    model.addAttribute("errorTotalDuration", errors.get("totalDuration"));
                    model.addAttribute("errorPrice", errors.get("price"));
                    model.addAttribute("errorCategories", errors.get("categoryIds"));
                }
                Set<Long> selectedCategoryIdSet = new HashSet<>();
                if(courseRequest.getCategoryIds() != null){
                    for (Long selected : courseRequest.getCategoryIds()) {
                        selectedCategoryIdSet.add(selected);
                    }
                }else {
                    selectedCategoryIdSet.add(0L);
                }

                model.addAttribute("categories", categories);
                model.addAttribute("selectedCategoryIdSet", selectedCategoryIdSet);
                model.addAttribute("course", courseRequest);
                model.addAttribute("isUpdate", true);
                return "course-update";
            }else{
                model.addAttribute("course", courseRequest);
                model.addAttribute("isUpdate", true);
                model.addAttribute("errorMessage", "An unexpected error occurred. Please try again.");
                return "course-update";
            }

        }catch (Exception ex)
        {
            ex.printStackTrace();
            return "error";
        }
    }


}

