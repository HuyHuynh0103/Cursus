package org.example.frontend.model.response;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Setter
@Getter
public class CategoryResponse implements Serializable {
    private Long categoryId;

    @Size(min = 2, max = 55, message = "Category name must be between 2 and 55 characters")
    @NotBlank(message = "Category name cannot be blank")
    private String categoryName;

    @NotNull(message = "Category status cannot be null")
    private Boolean categoryStatus;
}
