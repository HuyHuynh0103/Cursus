package com.fsa.cursus.service.impl;


import com.fsa.cursus.exception.DataNotFoundException;
import com.fsa.cursus.model.entity.Chapter;
import com.fsa.cursus.model.entity.Course;
import com.fsa.cursus.model.request.ChapterRequest;
import com.fsa.cursus.repository.ChapterRepository;
import com.fsa.cursus.repository.CourseRepository;
import com.fsa.cursus.service.ChapterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChapterServiceImpl implements ChapterService {
    @Autowired
    private ChapterRepository chapterRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Override
    public Chapter getChapterById(Long chapterId){
        return chapterRepository.findById(chapterId).orElse(null);
    }

    @Override
    public Page<Chapter> getAllChaptersByCourseId(Long courseId, Pageable pageable) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new DataNotFoundException("CourseId " + courseId + " Not Found"));
        return chapterRepository.findByCourse_CourseId(courseId, pageable);
    }

    @Override
    public Chapter saveChapter(ChapterRequest chapterRequest) {
        Chapter chapter = null;

        if (chapterRequest.getChapterId() == 0) {
            // Creating a new chapter
            chapter = new Chapter();
            chapter.setCourse(courseRepository.findById(chapterRequest.getCourseId())
                    .orElseThrow(() -> new DataNotFoundException("Course not found")));
            chapter.setCreatedAt(System.currentTimeMillis());
            chapter.setUpdatedAt(0);
        } else {
            // Updating an existing chapter
            chapter = getChapterById(chapterRequest.getChapterId());
            chapter.setUpdatedAt(System.currentTimeMillis());
        }

        // Set common fields
        chapter.setTitle(chapterRequest.getTitle());
        chapter.setDescription(chapterRequest.getDescription());
        chapter.setStatus(chapterRequest.isStatus());

        chapter.setCourse(courseRepository.findById(chapterRequest.getCourseId())
                .orElseThrow(() -> new DataNotFoundException("Course not found")));

        return chapterRepository.save(chapter);
    }

    


}
