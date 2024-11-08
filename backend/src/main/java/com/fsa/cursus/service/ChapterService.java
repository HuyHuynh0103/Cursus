package com.fsa.cursus.service;



import com.fsa.cursus.model.entity.Chapter;
import com.fsa.cursus.model.request.ChapterRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ChapterService {
    Chapter getChapterById(Long chapterId);
    Page<Chapter> getAllChaptersByCourseId(Long courseId, Pageable pageable);
    public Chapter saveChapter(ChapterRequest request);
}
