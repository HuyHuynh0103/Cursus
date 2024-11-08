package com.fsa.cursus.controller;


import com.fsa.cursus.exception.DataNotFoundException;
import com.fsa.cursus.model.entity.Account;
import com.fsa.cursus.model.entity.Chapter;
import com.fsa.cursus.model.entity.Course;
import com.fsa.cursus.model.mapper.ChapterMapper;
import com.fsa.cursus.model.request.ChapterRequest;
import com.fsa.cursus.model.response.ApiResponse;
import com.fsa.cursus.security.CustomUserDetails;
import com.fsa.cursus.service.ChapterService;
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

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping(value = "/api/chapters")
public class ChapterController {
    @Autowired
    private ChapterService chapterService;

    @Autowired
    private ChapterMapper chapterMapper;

    // Get all chapters by course ID with pagination
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    @GetMapping("/course")
    public ResponseEntity<ApiResponse> getAllChaptersByCourseId(
            @RequestParam(required = true) Long courseId,
            @RequestParam(defaultValue = "1") Integer currentPage,
            @RequestParam(defaultValue = "10") Integer size) {
        Pageable pageable = PageRequest.of(currentPage - 1, size);
        Page<Chapter> chapterPage = chapterService.getAllChaptersByCourseId(courseId, pageable);

        ApiResponse apiResponse = new ApiResponse();
        apiResponse.ok(chapterMapper.convertToDTO(chapterPage.getContent()));
        apiResponse.setPaginationMetadata(chapterPage.getTotalElements(), chapterPage.getTotalPages(), currentPage, size);

        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    // Lấy thông tin theo chapter ID
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    @GetMapping(value = "/{chapterId}")
    public ResponseEntity<ApiResponse> getChapterById(@PathVariable Long chapterId){

        Chapter chapter = chapterService.getChapterById(chapterId);

        ApiResponse apiResponse = new ApiResponse();
        if (chapter != null){
            apiResponse.ok("OK", chapterMapper.convertToDTO(chapter));
        } else {
            apiResponse.ok("Chapter cannot be found", HttpStatus.NOT_FOUND);
        }

        return ResponseEntity.ok(apiResponse);
    }


    // Update an existing chapter by ID
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    @PutMapping("/{chapterId}")
    public ResponseEntity<ApiResponse> updateChapter(
            @Valid @RequestBody ChapterRequest chapterRequest,
            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            ApiResponse apiResponse = new ApiResponse();
            apiResponse.setMessage("Validation Error");
            return new ResponseEntity<>(apiResponse, HttpStatus.BAD_REQUEST);
        }
        try {
            chapterRequest.setUpdateAt(System.currentTimeMillis());
            Chapter updatedChapter = chapterService.saveChapter(chapterRequest);
            ApiResponse apiResponse = new ApiResponse();
            apiResponse.ok(chapterMapper.convertToDTO(updatedChapter));
            return new ResponseEntity<>(apiResponse, HttpStatus.OK);
        } catch (DataNotFoundException e) {
            ApiResponse apiResponse = new ApiResponse();
            apiResponse.setMessage(e.getMessage());
            return new ResponseEntity<>(apiResponse, HttpStatus.NOT_FOUND);
        }
    }

    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    @PostMapping("/course/{courseId}")
    public ResponseEntity<ApiResponse> saveChapter(
            @PathVariable Long courseId,
            @RequestBody @Valid ChapterRequest chapterRequest,
            BindingResult bindingResult) {

        ApiResponse apiResponse = new ApiResponse();

        if (bindingResult.hasErrors()) {
            apiResponse.setMessage("Validation Error: " + bindingResult.getFieldErrors());
            return new ResponseEntity<>(apiResponse, HttpStatus.BAD_REQUEST);
        }

        try {
            // Set the course ID in ChapterRequest from the path variable
            chapterRequest.setCourseId(courseId);

//            // Setting creation and update timestamps
//            long currentTimeMillis = System.currentTimeMillis();
//            chapterRequest.setCreateAt(currentTimeMillis);
//            chapterRequest.setUpdateAt(currentTimeMillis);

            // Save the chapter
            Chapter result = chapterService.saveChapter(chapterRequest);
            apiResponse.ok(chapterMapper.convertToDTO(result));
            return new ResponseEntity<>(apiResponse, HttpStatus.CREATED);
        } catch (DataNotFoundException e) {
            apiResponse.setMessage("Course not found: " + e.getMessage());
            return new ResponseEntity<>(apiResponse, HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            apiResponse.setMessage("Failed to save chapter: " + e.getMessage());
            return new ResponseEntity<>(apiResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}
