package org.example.frontend.model.response;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Setter
@Getter
public class CategoryResponse implements Serializable {
    private Long categoryId;
    private String categoryName;
    private Boolean categoryStatus;
}
