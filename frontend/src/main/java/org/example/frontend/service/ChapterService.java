package org.example.frontend.service;

import org.example.frontend.model.request.ChapterRequest;
import org.example.frontend.model.response.ApiResponse;
import org.example.frontend.model.response.ChapterResponse;

import java.util.List;

public interface ChapterService {
    // Hiện thị chương học theo ID với token truy cập
    ApiResponse<ChapterResponse> getChapterById(Long chapterId, String accessToken);

    ApiResponse<ChapterResponse> saveChapterByCourseId(Long courseId, ChapterRequest chapterRequest, String accessToken);

    // Lấy danh sách chapter theo courseId với phân trang và token truy cập
    ApiResponse<List<ChapterResponse>> getChaptersByCourseId(Long courseId, int currentPage, int size, String accessToken);

    // Distinct fetch method
    ApiResponse fetchChapterDetails(Long chapterId, String accessToken);

    ApiResponse updateChapter(ChapterRequest chapterRequest, String accessToken);
    ApiResponse<ChapterResponse> createChapter(ChapterRequest chapterRequest, String accessToken);
}
