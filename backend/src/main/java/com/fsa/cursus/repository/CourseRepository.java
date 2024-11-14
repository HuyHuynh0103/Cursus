package com.fsa.cursus.repository;

import com.fsa.cursus.model.entity.Account;
import com.fsa.cursus.model.entity.Category;
import com.fsa.cursus.model.entity.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    @Query("SELECT c.categorySet FROM Course c WHERE c.courseId = :courseId")
    Set<Category> findCategoriesByCourseId(@Param("courseId") Long courseId);
    Page<Course> findByAccount(Account account, Pageable pageable);

    Long countCourseByAccount(Account account);
}
