package com.fsa.cursus.controller;

import com.fsa.cursus.exception.DataNotFoundException;
import com.fsa.cursus.model.entity.Account;
import com.fsa.cursus.model.entity.Lesson;
import com.fsa.cursus.model.mapper.LessonMapper;
import com.fsa.cursus.model.request.LessonRequest;
import com.fsa.cursus.model.response.ApiResponse;
import com.fsa.cursus.security.CustomUserDetails;
import com.fsa.cursus.service.FileService;
import com.fsa.cursus.service.LessonService;
import jakarta.validation.Valid;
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

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping(value = "/api/lessons")
public class LessonController {
    @Autowired
    private LessonService lessonService;

    @Autowired
    private LessonMapper lessonMapper;

    @Autowired
    FileService fileService;

    // Get lessons by chapter ID with pagination
//    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    @GetMapping("/chapter")
    public ResponseEntity<ApiResponse> getAllLessonsByChapterId(
            @RequestParam (required = true) Long chapterId,
            @RequestParam(defaultValue = "1") int currentPage,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(currentPage - 1, size);
        Page<Lesson> lessonPage = lessonService.getAllLessonsByChapterId(chapterId, pageable);

        ApiResponse apiResponse = new ApiResponse();
        apiResponse.ok(lessonMapper.convertToDTO(lessonPage.getContent()));
        apiResponse.setPaginationMetadata(lessonPage.getTotalElements(), lessonPage.getTotalPages(), currentPage, size);

        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    // Lấy thông tin theo lessonID
//    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    @GetMapping("/{lessonId}")
    public ResponseEntity<ApiResponse> getLessonById(@PathVariable Long lessonId){

        Lesson lesson = lessonService.getLessonById(lessonId);

        ApiResponse apiResponse = new ApiResponse();
        if (lesson != null){
            apiResponse.ok("OK", lessonMapper.convertToDTO(lesson));
        } else {
            apiResponse.ok("Lesson cannot be found", HttpStatus.NOT_FOUND);
        }

        return ResponseEntity.ok(apiResponse);
    }

    // Cập nhật thông tin của lesson
//    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    @PutMapping("/{lessonId}")
    public ResponseEntity<ApiResponse> updateLesson(
            @PathVariable Long lessonId,
            @Valid @RequestPart ("lesson") LessonRequest lessonRequest,
            BindingResult bindingResult,
            @RequestPart(value = "file", required = false) MultipartFile file)
             {

        Map<String, String> errors = new HashMap<>();

        // Check if there are any validation errors from model annotations
        if (bindingResult.hasErrors()) {
            bindingResult.getFieldErrors().forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
        }
        // If there are validation errors, return them in the response
        if (!errors.isEmpty()) {
            ApiResponse response = createApiResponse("Validation errors", null);
            response.setMetadata(errors);
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        // Lấy lesson cần cập nhật
        Lesson existingLesson = lessonService.getLessonById(lessonId);

        // Cập nhật thông tin lesson từ lessonRequest
        lessonRequest.setLessonId(lessonId);

        try{
            if (file != null) {
                String fileUrl = fileService.uploadVideoFile(file);
                lessonRequest.setVideo(fileUrl);
            } else {
                lessonRequest.setVideo(null);
            }

            lessonRequest.setUpdateAt(System.currentTimeMillis());
            // Lưu lesson đã cập nhật
            Lesson updatedLesson = lessonService.saveLesson(lessonRequest);

            ApiResponse apiResponse = new ApiResponse();
            apiResponse.ok("OK", lessonMapper.convertToDTO(updatedLesson));

            return ResponseEntity.ok(apiResponse);
        } catch (DataNotFoundException e) {
            ApiResponse apiResponse = new ApiResponse();
            apiResponse.setMessage(e.getMessage());
            return new ResponseEntity<>(apiResponse, HttpStatus.NOT_FOUND);
        }
    }

    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    @PostMapping("/chapter/{chapterId}")
    public ResponseEntity<ApiResponse> saveLesson(
            @PathVariable Long chapterId,
            @Valid @RequestPart ("lesson") LessonRequest lessonRequest,
            BindingResult bindingResult,
            @RequestPart(value = "file", required = false) MultipartFile file) {

        Map<String, String> errors = new HashMap<>();

        // Check if there are any validation errors from model annotations
        if (bindingResult.hasErrors()) {
            bindingResult.getFieldErrors().forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
        }
        // If there are validation errors, return them in the response
        if (!errors.isEmpty()) {
            ApiResponse response = createApiResponse("Validation errors", null);
            response.setMetadata(errors);
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        lessonRequest.setChapterId(chapterId);

        try {
        if (file != null) {
            String fileUrl = fileService.uploadVideoFile(file);
            lessonRequest.setVideo(fileUrl);
        } else {
            lessonRequest.setVideo(null);
        }

        ApiResponse apiResponse = new ApiResponse();
        // Save the lesson
        lessonRequest.setCreateAt(System.currentTimeMillis());
        Lesson createdLesson = lessonService.saveLesson(lessonRequest);
        apiResponse.ok("OK",lessonMapper.convertToDTO(createdLesson));

        return ResponseEntity.ok(apiResponse);

        } catch (DataNotFoundException e) {
            ApiResponse apiResponse = new ApiResponse();
            apiResponse.setMessage(e.getMessage());
            return new ResponseEntity<>(apiResponse, HttpStatus.NOT_FOUND);
        }
    }

    private ApiResponse createApiResponse(String message, Object data) {
        ApiResponse response = new ApiResponse();
        response.ok(message, data);
        return response;
    }
}

