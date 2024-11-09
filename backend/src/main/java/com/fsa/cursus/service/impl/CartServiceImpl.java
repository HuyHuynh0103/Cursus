package com.fsa.cursus.service.Impl;

import com.fsa.cursus.model.entity.Cart;
import com.fsa.cursus.repository.CartRepository;
import com.fsa.cursus.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CartServiceImpl implements CartService {

  /*
  *
  * Injections
  *
  * */
  @Autowired
  private CartRepository cartRepository;

  /*
  *
  * Implements methods
  *
  * */
  @Override
  public Cart saveCart(Cart cart) {
    return cartRepository.save(cart);
  }
}
