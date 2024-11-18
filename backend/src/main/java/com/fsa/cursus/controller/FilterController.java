package com.fsa.cursus.controller;

import com.fsa.cursus.model.entity.Course;
import com.fsa.cursus.model.mapper.CourseMapper;
import com.fsa.cursus.model.request.FilterRequest;
import com.fsa.cursus.model.response.ApiResponse;
import com.fsa.cursus.service.FilterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class FilterController {

  /*
  *
  * Injections
  *
  * */
  @Autowired
  private FilterService filterService;

  @Autowired
  CourseMapper courseMapper;

  /*
  *
  * Methods
  *
  * */
  @PostMapping("/filter/{page}/{totalPage}")
  public ResponseEntity<ApiResponse> filterByCategory(
    @RequestBody FilterRequest filterRequest,
    @PathVariable Integer page,
    @PathVariable Integer totalPage
  ) {
    ApiResponse apiResponse = new ApiResponse();
    Pageable pageable = PageRequest.of(page - 1, totalPage);

    // setting for name
    StringBuilder courseName = new StringBuilder();
    courseName
      .append("%")
      .append(filterRequest.getName())
      .append("%");

    // call service
    Page<Course> coursePage = filterService.filterCourse(pageable, filterRequest.getCategoryId(), courseName.toString());

    apiResponse.ok("OK", courseMapper.toCourse(coursePage.getContent()));
    apiResponse.setPaginationMetadata(
      coursePage.getTotalElements(),
      coursePage.getTotalPages(),
      coursePage.getNumber(),
      coursePage.getSize()
    );

    return new ResponseEntity<>(apiResponse, HttpStatus.OK);
  }
}
