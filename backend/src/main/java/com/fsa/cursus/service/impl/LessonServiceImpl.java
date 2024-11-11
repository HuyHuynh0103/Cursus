package com.fsa.cursus.service.impl;


import com.fsa.cursus.exception.DataNotFoundException;
import com.fsa.cursus.model.entity.Chapter;
import com.fsa.cursus.model.entity.Lesson;
import com.fsa.cursus.model.request.ChapterRequest;
import com.fsa.cursus.model.request.LessonRequest;
import com.fsa.cursus.repository.ChapterRepository;
import com.fsa.cursus.repository.LessonRepository;
import com.fsa.cursus.service.ChapterService;
import com.fsa.cursus.service.LessonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LessonServiceImpl implements LessonService {
    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private ChapterRepository chapterRepository;

    @Override
    public Lesson getLessonById(Long lessonId){
        return lessonRepository.findById(lessonId).orElse(null);
    }

    @Override
    public Page<Lesson> getAllLessonsByChapterId(Long chapterId, Pageable pageable) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new DataNotFoundException("Chapter ID Not Found"));
        return lessonRepository.findByChapter_ChapterId(chapterId, pageable);
    }

    @Override
    public Lesson saveLesson(LessonRequest lessonRequest) {
        Lesson lesson = null;

        if (lessonRequest.getLessonId() == 0) {
            // Creating a new lesson
            lesson = new Lesson();
            lesson.setChapter(chapterRepository.findById(lessonRequest.getChapterId())
                    .orElseThrow(() -> new DataNotFoundException("Course not found")));
            lesson.setCreatedAt(System.currentTimeMillis());
            lesson.setUpdatedAt(0);
            lesson.setVideo(lessonRequest.getVideo());

        } else {
            // Updating an existing chapter
            lesson = getLessonById(lessonRequest.getLessonId());
            lesson.setUpdatedAt(System.currentTimeMillis());
        }

        if (lessonRequest.getVideo() != null) {
            lesson.setVideo(lessonRequest.getVideo());
        }
        // Set common fields
        lesson.setTitle(lessonRequest.getTitle());
        lesson.setContent(lessonRequest.getContent());
        lesson.setDuration(lessonRequest.getDuration());
        lesson.setStatus(lessonRequest.isStatus());

        lesson.setChapter(chapterRepository.findById(lessonRequest.getChapterId())
                .orElseThrow(() -> new DataNotFoundException("ChapterId Not Found")));

        return lessonRepository.save(lesson);
    }
}
