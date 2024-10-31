package org.example.frontend.controller;


import jakarta.servlet.http.HttpSession;
import org.example.frontend.model.response.ApiResponse;
import org.example.frontend.model.response.AuthResponse;
import org.example.frontend.model.response.CategoryRespone;
import org.example.frontend.model.response.CourseResponse;
import org.example.frontend.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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

    }

