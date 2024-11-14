package com.fsa.cursus.model.response;

import com.fsa.cursus.model.request.CartDetailRequest;

import java.util.List;

public record PurchaseResponse(
  long accountId,
  long cartId,
  int totalItem,
  double totalPrice,
  long createAt,
  List<CartDetailRequest> cartDetailRequestList
) {
}
