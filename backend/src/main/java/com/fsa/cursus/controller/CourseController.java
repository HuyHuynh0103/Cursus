package com.fsa.cursus.controller;


import com.fsa.cursus.model.entity.Account;
import com.fsa.cursus.model.entity.Course;
import com.fsa.cursus.model.mapper.CourseMapper;
import com.fsa.cursus.model.request.CourseRequest;
import com.fsa.cursus.model.response.ApiResponse;
import com.fsa.cursus.security.CustomUserDetails;
import com.fsa.cursus.service.CourseService;
import jakarta.validation.Valid;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    @Autowired
    CourseService courseService;

    @Autowired
    CourseMapper courseMapper;


    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    @GetMapping("/account-courses")
    public ResponseEntity<ApiResponse> getByAccount(@RequestParam(defaultValue = "1") Integer currentPage,
                                                    @RequestParam(defaultValue = "5") Integer size, Authentication authentication
                                                    ) {
        CustomUserDetails customUserDetails = (CustomUserDetails) authentication.getPrincipal();
        Account account = customUserDetails.getAccount();

        Pageable pageable = PageRequest.of(currentPage - 1, size);
        Page<Course> coursePage = null;
        String accountRole = account.getRole();

        if (accountRole.equals("ADMIN")){
            coursePage = courseService.getByAccount(account.getAccountId(), pageable);
        }else {
            coursePage = courseService.getByAccount(account.getAccountId(), pageable);
        }

        ApiResponse response = new ApiResponse();

        response.ok("OK", courseMapper.toCourse(coursePage.getContent()));
        response.setPaginationMetadata(coursePage.getTotalElements(),
                coursePage.getTotalPages(),
                coursePage.getNumber(),
                coursePage.getSize());

        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse> saveCourse(@RequestBody CourseRequest courseRequest, Authentication authentication,
                                                  BindingResult bindingResult) {
        CustomUserDetails customUserDetails = (CustomUserDetails) authentication.getPrincipal();
        Account account = customUserDetails.getAccount();

        courseRequest.setTeacherId(account.getAccountId());

        Course savedCourse = courseService.saveCourse(courseRequest);
        ApiResponse response = createApiResponse("ok", courseMapper.toCourse(savedCourse));



        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/detail/{courseId}")
    public  ResponseEntity<ApiResponse> getByCourseId(@PathVariable Long courseId, Authentication authentication) {

        CustomUserDetails customUserDetails = (CustomUserDetails) authentication.getPrincipal();
        Account account = customUserDetails.getAccount();

        Course course = courseService.getCourseById(courseId);
        ApiResponse response = new ApiResponse();
        if (course != null) {
            response.ok("OK", courseMapper.toCourse(course));

        }else {

            response.ok("Course cannot be found", HttpStatus.NOT_FOUND);
        }

        return ResponseEntity.ok(response);
    }


    @PutMapping("/id/{courseId}")
    public ResponseEntity<ApiResponse> updateCourse(@PathVariable Long courseId, @RequestBody CourseRequest courseRequest) {

        Course updatedCourse = courseService.getCourseById(courseId);
        courseRequest.setCourseId(courseId);

        courseService.saveCourse(courseRequest);

        ApiResponse response = new ApiResponse();
        response.ok("OK", courseMapper.toCourse(updatedCourse));

        return ResponseEntity.ok(response);
    }


    private ApiResponse createApiResponse(String message, Object data) {
        ApiResponse response = new ApiResponse();
        response.ok(message, data);
        return response;
    }
}
