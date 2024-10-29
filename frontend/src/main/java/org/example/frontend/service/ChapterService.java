package org.example.frontend.service;

import org.example.frontend.model.request.ChapterRequest;
import org.example.frontend.model.response.ApiResponse;
import org.example.frontend.model.response.ChapterResponse;

import java.util.List;

public interface ChapterService {
    // Lấy tất cả chapter
    // ApiRespone chứa thông danh sách các Chapter
    ApiResponse getAllChapters(int currentPage, int size);

    // Hiện thị chương học theo ID
    ApiResponse getChapterById(Long chapterId);

    // Tạo chapter mới
    ApiResponse<ChapterResponse> createChapter(ChapterRequest chapterRequest);

    // Cập nhật thông tin chapter
    ApiResponse<ChapterResponse> updateChapter(Long chapterId,ChapterRequest chapterRequest);

    // Xóa chapter
    ApiResponse deleteChapter(Long chapterId);

}
