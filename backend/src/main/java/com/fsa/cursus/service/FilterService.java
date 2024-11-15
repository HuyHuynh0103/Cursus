package com.fsa.cursus.service;

import com.fsa.cursus.model.entity.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FilterService {

  Page<Course> filterCourse(Pageable pageable, Long categoryId, String courseName);
}
