package com.fsa.cursus.controller;



import com.fsa.cursus.exception.DataNotFoundException;
import com.fsa.cursus.model.entity.Lesson;
import com.fsa.cursus.model.mapper.LessonMapper;
import com.fsa.cursus.model.request.LessonRequest;
import com.fsa.cursus.model.response.ApiResponse;
import com.fsa.cursus.service.LessonService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api/lessons")
public class LessonController {
    @Autowired
    private LessonService lessonService;

    @Autowired
    private LessonMapper lessonMapper;

    // Get lessons by chapter ID with pagination
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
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
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    @GetMapping(value = "/{lessonId}")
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
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    @PutMapping("/{lessonId}")
    public ResponseEntity<ApiResponse> updateLesson(
            @Valid @RequestBody LessonRequest lessonRequest,
            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            ApiResponse apiResponse = new ApiResponse();
            apiResponse.setMessage("Validation Error");
            return new ResponseEntity<>(apiResponse, HttpStatus.BAD_REQUEST);
        }
        try{
            lessonRequest.setUpdateAt(System.currentTimeMillis());
            Lesson updatedLesson = lessonService.saveLesson(lessonRequest);
            ApiResponse apiResponse = new ApiResponse();
            apiResponse.ok(lessonMapper.convertToDTO(updatedLesson));
            return new ResponseEntity<>(apiResponse, HttpStatus.OK);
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
            @Valid @RequestBody LessonRequest lessonRequest,
            BindingResult bindingResult) {

        ApiResponse apiResponse = new ApiResponse();

        if (bindingResult.hasErrors()) {
            apiResponse.setMessage("Validation Error: " + bindingResult.getFieldErrors());
            return new ResponseEntity<>(apiResponse, HttpStatus.BAD_REQUEST);
        }

        try {
            // Set the chapter ID
            lessonRequest.setChapterId(chapterId);
//            // Setting creation and update time
//            long currentTimeMillis = System.currentTimeMillis();
//            lessonRequest.setCreateAt(currentTimeMillis);
//            lessonRequest.setUpdateAt(currentTimeMillis);

            // Save the lesson
            Lesson result = lessonService.saveLesson(lessonRequest);
            apiResponse.ok(lessonMapper.convertToDTO(result));
            return new ResponseEntity<>(apiResponse, HttpStatus.CREATED);
        } catch (DataNotFoundException e) {
            apiResponse.setMessage("Chapter not found: " + e.getMessage());
            return new ResponseEntity<>(apiResponse, HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            apiResponse.setMessage("Failed to save lesson: " + e.getMessage());
            return new ResponseEntity<>(apiResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}

