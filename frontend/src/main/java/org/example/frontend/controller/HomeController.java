package org.example.frontend.controller;

import org.example.frontend.model.response.ApiResponse;
import org.example.frontend.model.response.AuthResponse;
import org.example.frontend.service.AccountService;
import org.example.frontend.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping(value = {"", "/", "/home"})
public class HomeController {

    @Autowired
    private AccountService accountService;

    @Autowired
    private CourseService courseService;

    @GetMapping
    public String homePage(Model model, HttpSession session) {
        AuthResponse userLogin = (AuthResponse) session.getAttribute("userLogin");
        if (userLogin != null) {
            ApiResponse accountCountResponse = accountService.countAllAccounts(userLogin.getAccessToken());
            Integer count = (Integer) accountCountResponse.getPayload();
            model.addAttribute("accountCount", count);

            ApiResponse allCoursesCount = courseService.countAllCourses(userLogin.getAccessToken());
            Integer otherCount = (Integer) allCoursesCount.getPayload();
            model.addAttribute("allCoursesCount", otherCount);


            ApiResponse allCoursesCountByAccount = courseService.countAllCoursesByAccount(userLogin.getAccessToken());
            Integer instructorCount = (Integer) allCoursesCountByAccount.getPayload();
            model.addAttribute("instructorCount", instructorCount);

        } else {
            return "redirect:/login";
        }
        return "dashboard";
    }

}