package com.fsa.cursus.repository;


import com.fsa.cursus.model.entity.Chapter;
import com.fsa.cursus.model.entity.Lesson;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {
    Page<Lesson> findByChapter_ChapterId(Long chapterId, Pageable pageable);

}
