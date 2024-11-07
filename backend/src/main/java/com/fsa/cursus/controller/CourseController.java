package com.fsa.cursus.controller;


import com.fsa.cursus.model.entity.Account;
import com.fsa.cursus.model.entity.Category;
import com.fsa.cursus.model.entity.Course;
import com.fsa.cursus.model.mapper.CourseMapper;
import com.fsa.cursus.model.request.CourseRequest;
import com.fsa.cursus.model.response.ApiResponse;
import com.fsa.cursus.security.CustomUserDetails;
import com.fsa.cursus.service.CourseService;
import com.fsa.cursus.service.FileService;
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
import org.springframework.web.multipart.MultipartFile;

import java.util.Set;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    @Autowired
    CourseService courseService;

    @Autowired
    CourseMapper courseMapper;

    @Autowired
    FileService fileService;
//     Get course by Account
//    If admin => get all course, else get courses by instructor
//    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    @GetMapping("/account-courses")
    public ResponseEntity<ApiResponse> getByAccount(@RequestParam(defaultValue = "1") Integer currentPage,
                                                    @RequestParam(defaultValue = "5") Integer size, Authentication authentication
                                                    ) {
        CustomUserDetails customUserDetails = (CustomUserDetails) authentication.getPrincipal();
        Account account = customUserDetails.getAccount();

        Pageable pageable = PageRequest.of(currentPage - 1, size);
        Page<Course> coursePage = null;
        //If user is Admin => get all courses, else get course by Instructor
        if (account.getRole().equals("ADMIN") || account.getRole().equals("STUDENT")){
            coursePage = courseService.getAllCourses(pageable);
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

  @GetMapping("/all")
  public ResponseEntity<ApiResponse> getAllCourse(@RequestParam(defaultValue = "1") Integer currentPage,
                                                  @RequestParam(defaultValue = "5") Integer size) {
    Pageable pageable = PageRequest.of(currentPage - 1, size);
    Page<Course> coursePage = null;

    ApiResponse response = new ApiResponse();

    coursePage = courseService.getAllCourses(pageable);

    response.ok("OK", courseMapper.toCourse(coursePage.getContent()));
    response.setPaginationMetadata(coursePage.getTotalElements(),
      coursePage.getTotalPages(),
      coursePage.getNumber(),
      coursePage.getSize());

    return ResponseEntity.ok(response);
  }



//    save course
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse> saveCourse(@RequestPart("course") CourseRequest courseRequest,
                                                  Authentication authentication,
                                                  BindingResult bindingResult,
                                                  @RequestPart(value = "file", required = false) MultipartFile file) {
        CustomUserDetails customUserDetails = (CustomUserDetails) authentication.getPrincipal();
        Account account = customUserDetails.getAccount();

        // set Id of Instructor for newly create course
        courseRequest.setTeacherId(account.getAccountId());
        if (file != null) {
            String fileUrl = fileService.uploadFile(file);
            courseRequest.setImage(fileUrl);
        }else {
            courseRequest.setImage(null);
        }
        courseRequest.setCreateAt(System.currentTimeMillis());
        Course savedCourse = courseService.saveCourse(courseRequest);
        ApiResponse response = new ApiResponse();
        response.ok("OK", courseMapper.toCourse(savedCourse));

        return ResponseEntity.ok(response);
    }

//  Get course by id
    @GetMapping("/detail/{courseId}")
    public  ResponseEntity<ApiResponse> getByCourseId(@PathVariable Long courseId) {

        Course course = courseService.getCourseById(courseId);
        Set<Category> categorySet = course.getCategorySet();
        ApiResponse response = new ApiResponse();
        if (course != null) {
            response.ok("OK", courseMapper.toCourse(course));
        }else {
            response.ok("Course cannot be found", HttpStatus.NOT_FOUND);
        }

        return ResponseEntity.ok(response);
    }

//  Update existing course
    @PutMapping("/id/{courseId}")
    public ResponseEntity<ApiResponse> updateCourse(@PathVariable Long courseId,
                                                    @RequestPart("course") CourseRequest courseRequest,
                                                    @RequestPart(value = "file", required = false) MultipartFile file) {

        Course updatedCourse = courseService.getCourseById(courseId);
        courseRequest.setCourseId(courseId);
        if (file != null) {
            String fileUrl = fileService.uploadFile(file);
            courseRequest.setImage(fileUrl);
        }else {
            courseRequest.setImage(null);
        }
        courseRequest.setUpdateAt(System.currentTimeMillis());
        courseService.saveCourse(courseRequest);

        ApiResponse response = new ApiResponse();
        response.ok("OK", courseMapper.toCourse(updatedCourse));

        return ResponseEntity.ok(response);
    }

}
