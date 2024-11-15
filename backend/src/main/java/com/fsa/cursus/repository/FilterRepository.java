package com.fsa.cursus.repository;

import com.fsa.cursus.model.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Repository
public interface FilterRepository extends JpaRepository<Course, Long> {

  @Query("""
      SELECT co FROM Course co JOIN co.categorySet ca 
      WHERE ca.categoryId = :categoryId AND co.name LIKE :courseName
    """)
  Page<Course> findCourseByCategory(@Param("categoryId") Long categoryId, @Param("courseName") String courseName, Pageable pageable);

  @Query("""
      SELECT co FROM Course co JOIN co.categorySet ca 
      WHERE ca.categoryId = :categoryId
    """)
  Page<Course> findCourseByCategory(@Param("categoryId") Long categoryId, Pageable pageable);

  @Query("""
      SELECT co FROM Course co JOIN co.categorySet ca 
      WHERE co.name LIKE :courseName
    """)
  Page<Course> findCourseByCategory(@Param("courseName") String courseName, Pageable pageable);
}
