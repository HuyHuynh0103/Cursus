package org.example.frontend.controller;


import jakarta.servlet.http.HttpSession;

import org.example.frontend.model.request.CategoryRequest;
import org.example.frontend.model.request.CourseRequest;
import org.example.frontend.model.response.ApiResponse;
import org.example.frontend.model.response.AuthResponse;
import org.example.frontend.model.response.CategoryRespone;

import org.example.frontend.model.response.CourseResponse;
import org.example.frontend.service.CategoryService;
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
@RequestMapping(value = "/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping("/list")
    public String getAllCategory(Model model, @RequestParam(required = false, defaultValue = "1") Integer currentPage,
                                 @RequestParam(required = false, defaultValue = "5") Integer pageSize,
                                 HttpSession session) {
        try {
            AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
            if (userLogin == null) {
                return "redirect:/login";
            }
            ApiResponse<List<CategoryRespone>> apiResponse = categoryService.getAllCategories(currentPage, pageSize, userLogin.getAccessToken());

            System.out.println(apiResponse);

            List<CategoryRespone> categoryList = new ArrayList<>();
            Map<String, Object> metadata = new HashMap<>();

            if (apiResponse != null) {
                categoryList = apiResponse.getPayload();
                metadata = apiResponse.getMetadata();
            }

            model.addAttribute("categoryList", categoryList);
            model.addAttribute("totalPages", metadata.get("totalPages"));
            model.addAttribute("totalElements", metadata.get("totalElements"));
            model.addAttribute("currentPage", currentPage);
            model.addAttribute("size", pageSize);

            return "category-list";
        } catch (Exception ex) {
            ex.printStackTrace();
            return "error";
        }
    }


    //  Adding new course
    @GetMapping("/add")
    public String addCategory(Model model) {
        CategoryRespone categoryRespone = new CategoryRespone();
        categoryRespone.setCategoryId(0L);
        model.addAttribute("category",categoryRespone);
        model.addAttribute("isUpdate", false);
        return "category-update";
    }


    @PostMapping("/save")
    public String addCategory(@ModelAttribute("category") CategoryRequest category, BindingResult bindingResult, Model model, HttpSession session) {
        try
        {
            AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
            if (userLogin == null) {
                return "redirect:/login";
            }

            if (bindingResult.hasErrors()) {
                return "account-update"; // Return to the form if there are validation errors
            }

            ApiResponse apiResponse = categoryService.addCategory(category, userLogin.getAccessToken());
            if (apiResponse != null && apiResponse.getStatus().equals("SUCCESS"))
            {
                return "redirect:/category/list";
            }
            return "error";
        }catch (Exception ex)
        {
            ex.printStackTrace();
            return "error";
        }
    }

   // Update category
    @GetMapping("/update/{categoryId}")
    public String updateCategory(@PathVariable("categoryId") Long id, Model model, HttpSession session) {
        try {
            AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
            if (userLogin == null) {
                return "redirect:/login";
            }

            ApiResponse<CategoryRespone> apiResponse = categoryService.getCategoryById(id, userLogin.getAccessToken());
            if (apiResponse != null) {
                model.addAttribute("category", apiResponse.getPayload());
                model.addAttribute("isUpdate", true);
                return "category-update";
            }

            return "error"; // Return error view if fetching account data fails
        } catch (Exception ex) {
            ex.printStackTrace();
            return "error";
        }
    }

    @PostMapping("/update/{categoryId}")
    public String updateCategory(@PathVariable Long categoryId, @ModelAttribute CategoryRequest categoryRequest, BindingResult bindingResult, Model model, HttpSession session) {
        try
        {
            AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
            if (userLogin == null) {
                return "redirect:/login";
            }

            if (bindingResult.hasErrors()) {
                return "course-update"; // Return to the form if there are validation errors
            }
            categoryRequest.setCategoryId(categoryRequest.getCategoryId());
            ApiResponse apiResponse = categoryService.updateCategory(categoryRequest, userLogin.getAccessToken());
            if (apiResponse != null && apiResponse.getStatus().equals("SUCCESS"))
            {
                return "redirect:/category/list";
            }
            return "error";
        }catch (Exception ex)
        {
            ex.printStackTrace();
            return "error";
        }
    }

    //  Get category detail
    @GetMapping("/detail/{categoryId}")
    public String getCategoryById(@PathVariable("categoryId") Long id, Model model, HttpSession session) {
        try {
            AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
            if (userLogin == null) {
                return "redirect:/login";
            }

            ApiResponse<CategoryRespone> apiResponse = categoryService.getCategoryById(id, userLogin.getAccessToken());
            if (apiResponse != null) {
                model.addAttribute("category", apiResponse.getPayload());
                return "category-detail";
            }

            return "error"; // Return error view if fetching account data fails
        } catch (Exception ex) {
            ex.printStackTrace();
            return "error";
        }
    }
    }

