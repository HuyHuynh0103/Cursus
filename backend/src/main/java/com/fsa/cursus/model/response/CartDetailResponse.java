package com.fsa.cursus.model.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CartDetailResponse {

  private long cartDetailId;
  private long accountId;
  private long cartId;
  private long courseId;
}
