package com.fsa.cursus.service.Impl;

import com.fsa.cursus.model.entity.Cart;
import com.fsa.cursus.model.response.CartDetailResponse;
import com.fsa.cursus.model.response.CartSavedResponse;
import com.fsa.cursus.repository.CartRepository;
import com.fsa.cursus.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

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

  @Override
  public List<CartSavedResponse> getAllCartFromAccount(Long accountId) {
    List<Cart> cartList = cartRepository.getAllCartFromAccountId(accountId);
    List<CartSavedResponse> cartSavedResponseList = new ArrayList<>();

    if (!cartList.isEmpty()) {
      for (Cart cart : cartList) {
        CartSavedResponse cartSavedResponse = new CartSavedResponse();
        cartSavedResponse.setCartId(cart.getCartId());
        cartSavedResponse.setCreatedAt(cart.getCreatedAt());
        cartSavedResponse.setTotalItem(cart.getTotalItem());
        cartSavedResponse.setTotalPrice(cart.getTotalPrice());
        cartSavedResponseList.add(cartSavedResponse);
      }
    }

    return cartSavedResponseList;
  }
}
