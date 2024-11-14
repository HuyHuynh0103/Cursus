package com.fsa.cursus.model.response;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class CartSavedResponse implements Serializable {

  private long cartId;
  private long accountId;
  private int totalItem;
  private double totalPrice;
  private long createdAt;
}
