package com.fsa.cursus.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Set;

@Getter
@Setter
public class CourseRequest implements Serializable {

    // Khoá Học
    private Long courseId;

    @NotBlank(message = "cannot be blank")
    @Size(min = 3, max = 20, message = "Username must be between 3 and 20 characters")
    private String name;

    @NotBlank(message = "cannot be blank")
    private String description;

    private String image;

    @NotBlank(message = "cannot be blank")
    private String summary;

    @NotNull(message = "cannot be null")
    @PositiveOrZero(message = "No negative")
    private int totalDuration;

    @NotNull(message = "cannot be null")
    @PositiveOrZero(message = "No negative")
    private double price;

    private Long teacherId;

    @NotNull(message = "at least one category")
    private Set<Long> categoryIds;

    private long createAt;
    private long updateAt;
}
