package org.example.frontend.service;

import org.example.frontend.model.request.LessonRequest;
import org.example.frontend.model.response.ApiResponse;

public interface LessonService {
    // Lấy tất cả lesson
    // ApiRespone chứa thông danh sách các Lesson
    ApiResponse getAllLessons(int currentPage, int size);

    // Hiện thị bài học theo ID
    ApiResponse getLessonById(Long lessonId);

    // Tạo lesson mới
    ApiResponse createLesson(LessonRequest lessonRequest);

    // Cập nhật thông tin lesson
    ApiResponse updateLesson(Long lessonId, LessonRequest lessonRequest);

    // Xóa lesson
    ApiResponse deleteLesson(Long lessonId);

}
