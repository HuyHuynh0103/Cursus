package com.fsa.cursus.service;

import com.fsa.cursus.model.entity.Cart;
import com.fsa.cursus.model.response.CartSavedResponse;
import com.fsa.cursus.model.response.PurchaseResponse;

import java.util.List;

public interface CartService {

  Cart saveCart(Cart cart);

  List<CartSavedResponse> getAllCartFromAccount(Long accountId);

  void deleteCartFromAccount(Long accountId);

  PurchaseResponse purchaseCourse(Long account);

  boolean checkCourseHasBought(Long accountId, Long courseId);
}
