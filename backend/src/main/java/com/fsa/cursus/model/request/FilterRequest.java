package com.fsa.cursus.model.request;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import io.swagger.v3.oas.annotations.media.Schema;

@Getter
@Setter
public class FilterRequest implements Serializable {

  private Long categoryId;

  @Schema(defaultValue = "")
  private String name = "";

  private Integer minPrice;
  private Integer maxPrice;
}
