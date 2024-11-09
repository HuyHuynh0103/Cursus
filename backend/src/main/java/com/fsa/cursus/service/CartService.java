package com.fsa.cursus.service;

import com.fsa.cursus.model.entity.Cart;
import com.fsa.cursus.model.response.CartSavedResponse;

import java.util.List;

public interface CartService {

  Cart saveCart(Cart cart);
  List<CartSavedResponse> getAllCartFromAccount(Long accountId);
}
