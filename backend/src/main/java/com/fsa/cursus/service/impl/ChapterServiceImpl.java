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
    public List<Chapter> findAll(){
        return chapterRepository.findAll();
    }

    @Override
    public Page<Chapter> getAllChapters(Pageable pageable){
        return chapterRepository.findAll(pageable);
    }

    @Override
    public Chapter getChapterById(Long chapterId){
        return chapterRepository.findById(chapterId).orElse(null);
    }

    @Override
    public Chapter saveChapter(ChapterRequest request) {
        Chapter chapter = new Chapter();
        // Gán ID lại nếu không sẽ là null => thêm mới
        chapter.setChapterId(request.getChapterId());

        chapter.setTitle(request.getTitle());
        chapter.setDescription(request.getDescription());
        chapter.setStatus(request.isStatus());

        chapter.setCourse(courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new DataNotFoundException("Course not found")));

        return chapterRepository.save(chapter);
    }


    @Override
    public Page<Chapter> getAllChaptersByCourseId(Long courseId, Pageable pageable) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new DataNotFoundException("CourseId " + courseId + " Not Found"));
        return chapterRepository.findByCourse_CourseId(courseId, pageable);
    }


    @Override
    public Chapter createChapterByCourseId(Long courseId, ChapterRequest request) {
        Course course = courseRepository.findById(courseId).orElseThrow(() -> new DataNotFoundException("CourseId Not Found"));
        Chapter chapter = new Chapter();
        chapter.setTitle(request.getTitle());
        chapter.setDescription(request.getDescription());
        chapter.setStatus(request.isStatus());
        chapter.setCourse(course);

        return chapterRepository.save(chapter);
    }


    @Override
    public Chapter updateChapter(Long chapterId, ChapterRequest request) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new DataNotFoundException("Chapter with ID " + chapterId + " not found"));

        // Update the chapter fields from the request
        chapter.setTitle(request.getTitle());
        chapter.setDescription(request.getDescription());
        chapter.setStatus(request.isStatus());

        return chapterRepository.save(chapter);
    }


    @Override
    public boolean deleteChapterById(Long chapterId) {
        Chapter chapter = chapterRepository.findById(chapterId).orElse(null);
        if (chapter != null) {
            chapterRepository.delete(chapter);
            return true;
        }
        return false;
    }
}
