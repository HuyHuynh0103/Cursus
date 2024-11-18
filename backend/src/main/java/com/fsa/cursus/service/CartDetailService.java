package com.fsa.cursus.service;

import com.fsa.cursus.model.entity.Course;
import com.fsa.cursus.model.request.CartDetailRequest;
import com.fsa.cursus.model.response.CartDetailResponse;
import com.fsa.cursus.model.response.CourseResponse;

import java.util.List;

public interface CartDetailService {

  List<CartDetailResponse> saveCartDetail(Long accountId, Long cartId, List<CartDetailRequest> cartDetailRequestList);

  List<CourseResponse> getAllCourseFromAccount(Long accountId);
}
