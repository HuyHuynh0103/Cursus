package org.example.frontend.service;

import org.example.frontend.model.request.ChapterRequest;
import org.example.frontend.model.request.LessonRequest;
import org.example.frontend.model.response.ApiResponse;
import org.example.frontend.model.response.ChapterResponse;
import org.example.frontend.model.response.LessonResponse;

import java.util.List;

public interface LessonService {
    ApiResponse<List<LessonResponse>> getAllLessons(int currentPage, int size, String accessToken);

    ApiResponse<List<LessonResponse>> getLessonsByChapterId(Long chapterId, int currentPage, int size, String accessToken);

    ApiResponse<LessonResponse> getLessonById(Long lessonId, String accessToken);

    ApiResponse<LessonResponse> createLesson(LessonRequest lessonRequest, String accessToken);

    ApiResponse<LessonResponse> updateLesson(LessonRequest lessonRequest, String accessToken);

    ApiResponse<Void> deleteLesson(Long lessonId, String accessToken);

    ApiResponse<LessonResponse> saveLessonByChapterId(Long chapterId, LessonRequest lessonRequest, String accessToken);
}
