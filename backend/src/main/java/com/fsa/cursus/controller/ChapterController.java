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
    @GetMapping("/course/{courseId}")
    public ResponseEntity<ApiResponse> getAllChaptersByCourseId(
            @PathVariable Long courseId,
            @RequestParam(defaultValue = "1") Integer currentPage,
            @RequestParam(defaultValue = "10") Integer size) {
        try {
            Pageable pageable = PageRequest.of(currentPage - 1, size);
            System.out.println("Fetching chapters for courseId: " + courseId + " with pageable: " + pageable);

            Page<Chapter> chapterPage = chapterService.getAllChaptersByCourseId(courseId, pageable);

            System.out.println("Chapters found: " + chapterPage.getContent().size());

            ApiResponse apiResponse = new ApiResponse();
            apiResponse.ok(chapterMapper.convertToDTO(chapterPage.getContent()));
            apiResponse.setPaginationMetadata(chapterPage.getTotalElements(), chapterPage.getTotalPages(), currentPage, size);

            return new ResponseEntity<>(apiResponse, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            ApiResponse errorResponse = new ApiResponse();
            errorResponse.setMessage("Error fetching chapters: " + e.getMessage());
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Lấy thông tin theo chapter ID
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    @GetMapping(value = "/{chapterId}")
    public ResponseEntity<ApiResponse> getChapterById(@PathVariable Long chapterId){
        Chapter chapter = chapterService.getChapterById(chapterId);

        if(chapter == null) {
            // trả về 404
            return ResponseEntity.notFound().build();
        }
        // trả về 200
        ApiResponse response = new ApiResponse();
        response.ok("OK", chapterMapper.convertToDTO(chapter));

        return ResponseEntity.ok(response);
    }

    // Tạo mới thông tin chapter
    // Create a new chapter
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    @PostMapping("/create")
    public ResponseEntity<ApiResponse> createChapter(
            @Valid @RequestBody ChapterRequest request,
            BindingResult bindingResult) {

        ApiResponse apiResponse = new ApiResponse();

        if (bindingResult.hasErrors()) {
            apiResponse.setMessage("Validation Error: " + bindingResult.getFieldErrors());
            return new ResponseEntity<>(apiResponse, HttpStatus.BAD_REQUEST);
        }

        try {
            // Save the chapter
            Chapter result = chapterService.saveChapter(request);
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

    // Update an existing chapter by ID
    @PutMapping("/{chapterId}")
    public ResponseEntity<ApiResponse> updateChapter(
            @PathVariable Long chapterId,
            @Valid @RequestBody ChapterRequest request,
            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            ApiResponse apiResponse = new ApiResponse();
            apiResponse.setMessage("Validation Error");
            return new ResponseEntity<>(apiResponse, HttpStatus.BAD_REQUEST);
        }

        try {
            Chapter updatedChapter = chapterService.updateChapter(chapterId, request);
            ApiResponse apiResponse = new ApiResponse();
            apiResponse.ok(chapterMapper.convertToDTO(updatedChapter));
            return new ResponseEntity<>(apiResponse, HttpStatus.OK);
        } catch (DataNotFoundException e) {
            ApiResponse apiResponse = new ApiResponse();
            apiResponse.setMessage(e.getMessage());
            return new ResponseEntity<>(apiResponse, HttpStatus.NOT_FOUND);
        }
    }

    // Create a new chapter by course ID
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    @PostMapping("/course/{courseId}")
    public ResponseEntity<ApiResponse> createChapterByCourseId(@PathVariable Long courseId,
                                                               @Valid @RequestBody ChapterRequest request,
                                                               BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            ApiResponse apiResponse = new ApiResponse();
            apiResponse.setMessage("Validation Error");
            return new ResponseEntity<>(apiResponse, HttpStatus.BAD_REQUEST);
        }

        Chapter result = chapterService.createChapterByCourseId(courseId, request);
        ApiResponse apiResponse = new ApiResponse();
        apiResponse.ok(chapterMapper.convertToDTO(result));
        return new ResponseEntity<>(apiResponse, HttpStatus.CREATED);
    }


    // Delete chapter by ID
    @DeleteMapping("/{chapterId}")
    public ResponseEntity<ApiResponse> deleteChapter(@PathVariable Long chapterId) {
        boolean isDeleted = chapterService.deleteChapterById(chapterId);
        ApiResponse apiResponse = new ApiResponse();

        if (isDeleted) {
            apiResponse.setMessage("Delete success");
            return new ResponseEntity<>(apiResponse, HttpStatus.OK);
        }
        apiResponse.setMessage("Delete fail");
        return new ResponseEntity<>(apiResponse, HttpStatus.BAD_REQUEST);
    }
}
