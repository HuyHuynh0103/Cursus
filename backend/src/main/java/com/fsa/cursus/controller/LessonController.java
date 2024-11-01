package com.fsa.cursus.controller;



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
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping(value = "/api/lessons")
public class LessonController {
    @Autowired
    private LessonService lessonService;

    @Autowired
    private LessonMapper lessonMapper;

    // Lấy tất cả danh sách theo paging
    @GetMapping
    public ResponseEntity<ApiResponse> getAll(@RequestParam(defaultValue = "1") Integer currentPage,
                                              @RequestParam(defaultValue = "10") Integer size){
        Pageable pageable = PageRequest.of(currentPage -1, size);
        Page<Lesson> lessonPage = lessonService.getAllLessons(pageable);

        //Tạo đối tượng ApiRespone để trả v kết quả
        ApiResponse apiResponse = new ApiResponse();
        apiResponse.ok(lessonMapper.convertToDTO(lessonPage.getContent()));
        apiResponse.setPaginationMetadata(lessonPage.getTotalElements(), lessonPage.getTotalPages(), currentPage, size);
        // Trả về phản hồi với trạng thái HTTP OK (200)
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    // Lấy thông tin theo lessonID
    @GetMapping(value = "/{lessonId}")
    public ResponseEntity<ApiResponse> getLessonById(@PathVariable Long lessonId){
        Lesson lesson = lessonService.getLessonById(lessonId);

        if(lesson == null) {
            // trả về 404
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        }
        // trả về 200
        ApiResponse apiResponse = new ApiResponse();
        apiResponse.ok(lessonMapper.convertToDTO(lesson));
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    // Tạo mới thông tin Lesson
    @PostMapping
    public ResponseEntity<ApiResponse> createAndUpdateLesson(@Valid @RequestBody LessonRequest request,
                                     BindingResult bindingResult){
        // Nếu có lỗi
        if (bindingResult.hasErrors()){
            ApiResponse apiResponse = new ApiResponse();
            apiResponse.setMessage("Lỗi nhập liệu");
            return new ResponseEntity<>(apiResponse, HttpStatus.BAD_REQUEST);
        }
        // Dùng service để lưu Lesson mới vào csdl
        Lesson result = lessonService.saveLesson(request);
        // Trả về Lesson mới tạo với trạng thái 200
        ApiResponse apiResponse = new ApiResponse();
        apiResponse.ok(lessonMapper.convertToDTO(result));
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    // Cập nhật thông tin của lesson
    @PutMapping
    public ResponseEntity<ApiResponse> updateLesson(@RequestBody LessonRequest lesson, @PathVariable Long lessonId, BindingResult bindingResult){
        // gọi lại phương thức create trên
        return createAndUpdateLesson(lesson, bindingResult);
    }

    // Create a new lesson by chapter ID
    @PostMapping("/chapter/{chapterId}")
    public ResponseEntity<ApiResponse> createLessonByChapterId(@PathVariable Long chapterId,
                                                               @Valid @RequestBody LessonRequest request,
                                                               BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            ApiResponse apiResponse = new ApiResponse();
            apiResponse.setMessage("Validation Error");
            return new ResponseEntity<>(apiResponse, HttpStatus.BAD_REQUEST);
        }

        Lesson result = lessonService.createLessonByChapterId(chapterId, request);
        ApiResponse apiResponse = new ApiResponse();
        apiResponse.ok(lessonMapper.convertToDTO(result));
        return new ResponseEntity<>(apiResponse, HttpStatus.CREATED);
    }

    @DeleteMapping(value = "/{lessonId}")
    public ResponseEntity<ApiResponse> deleteLesson(@PathVariable Long lessonId){
        boolean temp = lessonService.deleteLessonById(lessonId);
        ApiResponse apiResponse = new ApiResponse();
        if (temp) {
            apiResponse.setMessage("Delete sucess");
            return new ResponseEntity<>(apiResponse, HttpStatus.OK);

        }
            apiResponse.setMessage("Delete fail");
        return new ResponseEntity<>(apiResponse, HttpStatus.BAD_REQUEST);
    }
}
