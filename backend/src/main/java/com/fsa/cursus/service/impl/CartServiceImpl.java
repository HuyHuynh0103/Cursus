package com.fsa.cursus.service.impl;

import com.fsa.cursus.model.entity.Account;
import com.fsa.cursus.model.entity.Cart;
import com.fsa.cursus.model.entity.CartDetail;
import com.fsa.cursus.model.entity.Course;
import com.fsa.cursus.model.request.CartDetailRequest;
import com.fsa.cursus.model.response.CartSavedResponse;
import com.fsa.cursus.model.response.PurchaseResponse;
import com.fsa.cursus.repository.CartRepository;
import com.fsa.cursus.service.AccountService;
import com.fsa.cursus.service.CartDetailService;
import com.fsa.cursus.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CartServiceImpl implements CartService {

  /*
  *
  * Injections
  *
  * */
  @Autowired
  private CartRepository cartRepository;

  @Autowired
  private CartDetailService cartDetailService;

  @Autowired
  private AccountService accountService;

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

  @Override
  public void deleteCartFromAccount(Long accountId) {
    cartRepository.deleteCartFromAccount(accountId);
  }

  @Override
  public PurchaseResponse purchaseCourse(Long accountId) {
    /*
    *
    * 1. Get all course in cart with accountId
    *
    * */
    List<Course> courseList = accountService.readAllCourseFromAccount(accountId);

    /*
    *
    * 2. Calc totalItem and totalPrice and createdAt + SetAccount
    *
    * */
    List<CartDetailRequest> cartDetailRequestList = new ArrayList<>();
    int totalItem = courseList.size();
    double totalPrice = 0;
    long createAt = System.currentTimeMillis();

    for (Course c : courseList) {
      CartDetailRequest cartDetailRequest = new CartDetailRequest();
      cartDetailRequest.setCourseId(c.getCourseId());
      cartDetailRequestList.add(cartDetailRequest);
      totalPrice += c.getPrice();
    }

    /*
    *
    * 3. Create cartId
    *
    * */
    Account account = new Account();
    account.setAccountId(accountId);

    Cart cart = new Cart();
    cart.setAccount(account);
    cart.setTotalItem(totalItem);
    cart.setTotalPrice(totalPrice);
    cart.setCreatedAt(createAt);

    Cart cartSave = saveCart(cart);
    long cartId = cartSave.getCartId();

    /*
    *
    * 4. Adding all item in cart to cartId
    *
    * */
    cartDetailService.saveCartDetail(accountId, cartId, cartDetailRequestList);

    /*
    *
    * 5. Delete all course in cartTemp
    *
    * */
    deleteCartFromAccount(accountId);

    /*
    *
    * 6. Set value for returning
    *
    * */
    PurchaseResponse purchaseResponse = new PurchaseResponse(
      accountId,
      cartId,
      totalItem,
      totalPrice,
      createAt,
      cartDetailRequestList
    );


    return purchaseResponse;
  }

  @Override
  public boolean checkCourseHasBought(Long accountId, Long courseId) {
    Optional<CartDetail> cartDetail = cartRepository.checkCourseHasBought(accountId, courseId);
    if (cartDetail.isPresent()) {
      return true;
    }
    return false;
  }
}
