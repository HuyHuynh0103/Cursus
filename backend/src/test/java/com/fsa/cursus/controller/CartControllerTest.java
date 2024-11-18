package com.fsa.cursus.controller;

import com.fsa.cursus.service.AccountService;
import com.fsa.cursus.service.CartService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.Mockito.*;


public class CartControllerTest {

  /**
   *
   * Injections
   *
   * **/
  @Mock
  private AccountService accountService;

  @Mock
  private CartService cartService;

  @BeforeEach
  public void setup() {
    MockitoAnnotations.openMocks(this);

    // Setup for insert cart at first
    when(accountService.insertCourseIntoCart(113L, 5L)).thenReturn("Add course to cart successful");
    when(accountService.insertCourseIntoCart(113L, 80L)).thenReturn("Add course to cart successful");
    when(accountService.insertCourseIntoCart(113L, 81L)).thenReturn("Add course to cart successful");
    when(accountService.insertCourseIntoCart(113L, 82L)).thenReturn("Add course to cart successful");
  }

  /**
   *
   * Unit test
   *
   * **/

  /**
   *
   * 1. add to cart
   *
   * **/
  // SUCCESS
  @Test
  public void addToCartSuccess() {
    when(accountService.insertCourseIntoCart(113L, 5L)).thenReturn("Add course to cart successful");
    String expect = accountService.insertCourseIntoCart(113L, 5L);
    String actual = "Add course to cart successful";
    Assertions.assertEquals(expect, actual);
    verify(accountService, times(1)).insertCourseIntoCart(113L, 5L);
  }

  // ERROR
  @Test
  public void addToCartCourseError() {
    when(accountService.insertCourseIntoCart(113L, 512398123L)).thenReturn("Course not found");
    String expect = accountService.insertCourseIntoCart(113L, 512398123L);
    String actual = "Course not found";
    Assertions.assertEquals(expect, actual);
    verify(accountService, times(1)).insertCourseIntoCart(113L, 512398123L);
  }

  @Test
  public void addToCartAccountError() {
    when(accountService.insertCourseIntoCart(1138382374823423L, 5L)).thenReturn("Account not found");
    String expect = accountService.insertCourseIntoCart(1138382374823423L, 5L);
    String actual = "Account not found";
    Assertions.assertEquals(expect, actual);
    verify(accountService, times(1)).insertCourseIntoCart(1138382374823423L, 5L);
  }

  @Test
  public void addToCartCourseAndAccountError() {
    when(accountService.insertCourseIntoCart(1138382374823423L, 512398123L)).thenReturn("Course not found, Account not found");
    String expect = accountService.insertCourseIntoCart(1138382374823423L, 512398123L);
    String actual = "Course not found, Account not found";
    Assertions.assertEquals(expect, actual);
    verify(accountService, times(1)).insertCourseIntoCart(1138382374823423L, 512398123L);
  }

  /**
   *
   * 2. check course has bought
   *
   * **/
  // SUCCESS
  @Test
  public void checkCourseHasBoughtSuccess() {
    when(cartService.checkCourseHasBought(113L, 5L)).thenReturn(true);
    boolean expect = cartService.checkCourseHasBought(113L, 5L);
    boolean actual = true;
    Assertions.assertEquals(expect, actual);
    verify(cartService, times(1)).checkCourseHasBought(113L, 5L);
  }

  // ERROR
  @Test
  public void checkCourseHasBoughtError() {
    when(cartService.checkCourseHasBought(113L, 90L)).thenReturn(false);
    boolean expect = cartService.checkCourseHasBought(113L, 90L);
    boolean actual = false;
    Assertions.assertEquals(expect, actual);
    verify(cartService, times(1)).checkCourseHasBought(113L, 90L);
  }
}
