package org.example.frontend.service;

import org.example.frontend.model.request.ChapterRequest;
import org.example.frontend.model.response.ApiResponse;
import org.example.frontend.model.response.ChapterResponse;

import java.util.List;

public interface ChapterService {
    // Lấy tất cả chapter với phân trang và token truy cập
    ApiResponse<List<ChapterResponse>> getAllChapters(int currentPage, int size, String accessToken);

    // Hiện thị chương học theo ID với token truy cập
    ApiResponse<ChapterResponse> getChapterById(Long chapterId, String accessToken);

    // Tạo chapter mới với token truy cập
    ApiResponse<ChapterResponse> createChapter(ChapterRequest chapterRequest, String accessToken);

    ApiResponse<ChapterResponse> saveChapterByCourseId(Long courseId, ChapterRequest chapterRequest, String accessToken);

    // Xóa chapter với token truy cập
    ApiResponse<Void> deleteChapter(Long chapterId, String accessToken);

    // Lấy danh sách chapter theo courseId với phân trang và token truy cập
    ApiResponse<List<ChapterResponse>> getChaptersByCourseId(Long courseId, int currentPage, int size, String accessToken);

    // Cập nhật thông tin chapter với token truy cập
    ApiResponse<ChapterResponse> updateChapter(ChapterRequest chapterRequest, String accessToken);

    // Distinct fetch method
    ApiResponse fetchChapterDetails(Long chapterId, String accessToken);
}
