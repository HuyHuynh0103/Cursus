package com.fsa.cursus.service.impl;

import com.fsa.cursus.model.entity.*;
import com.fsa.cursus.model.request.CartDetailRequest;
import com.fsa.cursus.model.response.AccountResponse;
import com.fsa.cursus.model.response.CartDetailResponse;
import com.fsa.cursus.model.response.CategoryResponse;
import com.fsa.cursus.model.response.CourseResponse;
import com.fsa.cursus.repository.AccountRepository;
import com.fsa.cursus.repository.CartDetailRepository;
import com.fsa.cursus.repository.CartRepository;
import com.fsa.cursus.repository.CourseRepository;
import com.fsa.cursus.service.CartDetailService;
import com.fsa.cursus.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class CartDetailServiceImpl implements CartDetailService {

  /*
  *
  * Injections
  *
  * */
  @Autowired
  private CartDetailRepository cartDetailRepository;

  @Autowired
  private AccountRepository accountRepository;

  @Autowired
  private CartRepository cartRepository;

  @Autowired
  private CourseRepository courseRepository;

  @Autowired
  private CourseService courseService;

  /*
  *
  * Implement methods
  *
  * */

  @Override
  public List<CartDetailResponse> saveCartDetail(
    Long accountId,
    Long cartId,
    List<CartDetailRequest> cartDetailRequestList) {

    List<CartDetailResponse> cartDetailList = new ArrayList<>();
    Optional<Account> account = accountRepository.findById(accountId);
    Optional<Cart> cart = cartRepository.findById(cartId);

    if (account.isPresent() && cart.isPresent()) {
      for (CartDetailRequest cartDetailRequest : cartDetailRequestList) {
        Optional<Course> course = courseRepository.findById(cartDetailRequest.getCourseId());

        if (course.isPresent()) {
          CartDetail cartDetail = new CartDetail();
          CartDetailResponse cartDetailResponse = new CartDetailResponse();

          cartDetail.setCart(cart.get());
          cartDetail.setAccount(account.get());
          cartDetail.setCourse(course.get());

          CartDetail savedCart = cartDetailRepository.save(cartDetail);

          cartDetailResponse.setCartDetailId(savedCart.getId());
          cartDetailResponse.setCourseId(savedCart.getCourse().getCourseId());
          cartDetailResponse.setCartId(savedCart.getCart().getCartId());
          cartDetailResponse.setAccountId(savedCart.getAccount().getAccountId());

          cartDetailList.add(cartDetailResponse);
        }
      }
    }

    return cartDetailList;
  }

  @Override
  public List<CourseResponse> getAllCourseFromAccount(Long accountId) {
    List<CartDetail> cartDetailList = cartDetailRepository.getCartDetailFromAccount(accountId);
    List<CourseResponse> rsList = new ArrayList<>();

    for (CartDetail cartDetail : cartDetailList) {
      CourseResponse courseResponse = new CourseResponse();
      courseResponse.setCourseId(cartDetail.getCourse().getCourseId());
      courseResponse.setName(cartDetail.getCourse().getName());
      courseResponse.setDescription(cartDetail.getCourse().getDescription());
      courseResponse.setImage(cartDetail.getCourse().getImage());
      courseResponse.setSummary(cartDetail.getCourse().getSummary());
      courseResponse.setTotalDuration(cartDetail.getCourse().getTotalDuration());
      courseResponse.setPrice(cartDetail.getCourse().getPrice());

      // set category
      Set<CategoryResponse> categoryResponseSet = new HashSet<>();
      for (Category c : cartDetail.getCourse().getCategorySet()) {
        CategoryResponse categoryResponse = new CategoryResponse();
        categoryResponse.setCategoryId(c.getCategoryId());
        categoryResponse.setCategoryName(c.getCategoryName());
        categoryResponse.setCategoryStatus(c.getCategoryStatus());
        categoryResponseSet.add(categoryResponse);
      }

      courseResponse.setCategories(categoryResponseSet);

      // set account
      AccountResponse accountResponse = new AccountResponse();
      Course course = courseService.getCourseById(cartDetail.getCourse().getCourseId());

      accountResponse.setFullName(course.getAccount().getFullName());

      courseResponse.setAccount(accountResponse);
      rsList.add(courseResponse);
    }

    return rsList;
  }
}
