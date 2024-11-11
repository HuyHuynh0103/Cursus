package com.fsa.cursus.model.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class LessonRequest implements Serializable {
    // Bài học
    private Long lessonId;

    @NotNull(message = "Chapter ID is required")
    private Long chapterId;

    private Long courseId;

    @NotBlank(message = "Title cannot be blank")
    @Size(max = 150, message = "Title can have at most 150 characters")
    private String title;

    @NotBlank(message = "Content cannot be blank")
    private String content;

    private String video;

    @NotNull(message = "Duration is required")
    @PositiveOrZero(message = "Duration cannot be negative")
    private int duration;

    @NotNull(message = "Status is required")
    private boolean status;

    private long createAt;
    private long updateAt;


}
