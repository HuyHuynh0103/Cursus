package com.fsa.cursus.service.impl;

import com.fsa.cursus.model.entity.Course;
import com.fsa.cursus.model.mapper.CourseMapper;
import com.fsa.cursus.repository.CourseRepository;
import com.fsa.cursus.repository.FilterRepository;
import com.fsa.cursus.service.FilterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class FilterServiceImpl implements FilterService {

  /*
  *
  * Injections
  *
  * */
  @Autowired
  private CourseRepository courseRepository;

  @Autowired
  private FilterRepository filterRepository;

  /*
  *
  * Implements methods
  *
  * */
  @Override
  public Page<Course> filterCourse(Pageable pageable, Long categoryId, String courseName) {
    if (categoryId == 0) {
      return filterRepository.findCourseByCategory(courseName, pageable);
    } else if (courseName.isEmpty()) {
      return filterRepository.findCourseByCategory(categoryId, pageable);
    } else {
      return filterRepository.findCourseByCategory(categoryId, courseName, pageable);
    }
  }
}
