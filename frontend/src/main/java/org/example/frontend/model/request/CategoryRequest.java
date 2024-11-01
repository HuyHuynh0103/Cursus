package org.example.frontend.model.request;


import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Setter
@Getter
public class CategoryRequest implements Serializable {
    private Long categoryId;
    private String categoryName;
    private Boolean categoryStatus;
}
