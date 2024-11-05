package com.fsa.cursus.service.impl;


import com.fsa.cursus.exception.DataNotFoundException;
import com.fsa.cursus.model.entity.Chapter;
import com.fsa.cursus.model.entity.Lesson;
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
    public List<Lesson> findAll(){
        return lessonRepository.findAll();
    }

    @Override
    public Page<Lesson> getAllLessons(Pageable pageable){
        return lessonRepository.findAll(pageable);
    }

    @Override
    public Lesson getLessonById(Long lessonId){
        return lessonRepository.findById(lessonId).orElse(null);
    }


    @Override
    public Lesson saveLesson(LessonRequest request) {
        Lesson lesson = new Lesson();

        // Gán ID lại nếu không sẽ là null => thêm mới
        lesson.setLessonId(request.getLessonId());

        lesson.setTitle(request.getTitle());
        lesson.setContent(request.getContent());
        lesson.setVideo(request.getVideo());
        lesson.setDuration(request.getDuration());
        lesson.setStatus(request.isStatus());

        lesson.setChapter(chapterRepository.findById(request.getChapterId())
                .orElseThrow(() -> new DataNotFoundException("ChapterId Not Found")));

        return lessonRepository.save(lesson);
    }


    @Override
    public Page<Lesson> getAllLessonsByChapterId(Long chapterId, Pageable pageable) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new DataNotFoundException("Chapter ID Not Found"));

        return lessonRepository.findByChapter_ChapterId(chapterId, pageable);
    }


    @Override
    public Lesson createLessonByChapterId(Long chapterId, LessonRequest request) {

        Chapter chapter = chapterRepository.findById(chapterId).orElseThrow(() -> new DataNotFoundException("ChapterId Not Found"));

        Lesson lesson = new Lesson();
        lesson.setTitle(request.getTitle());
        lesson.setContent(request.getContent());
        lesson.setVideo(request.getVideo());
        lesson.setDuration(request.getDuration());
        lesson.setStatus(request.isStatus());
        lesson.setChapter(chapter);

        return lessonRepository.save(lesson);
    }




    @Override
    public Lesson updateLesson(Long lessonId, LessonRequest request) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new DataNotFoundException("Lesson with ID " + lessonId + " not found"));


        lesson.setTitle(request.getTitle());
        lesson.setContent(request.getContent());
        lesson.setVideo(request.getVideo());
        lesson.setDuration(request.getDuration());
        lesson.setStatus(request.isStatus());

        return lessonRepository.save(lesson);
    }


    @Override
    public boolean deleteLessonById(Long lessonId){
        Lesson lesson = lessonRepository.findById(lessonId).orElse(null);
        if(lesson != null){
            lessonRepository.delete(lesson);
            return true;
        }
        return false;
    }
}
