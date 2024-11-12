package com.fsa.cursus.model.request;

import com.fsa.cursus.model.entity.Course;
import com.fsa.cursus.model.entity.Lesson;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class ChapterRequest {
    @NotNull(message = "Chapter ID is required")
    private Long chapterId;

    @NotNull(message = "Course ID is required")
    private Long courseId;

    @NotBlank(message = "Title cannot be blank")
    @Size(max = 150, message = "Title can have at most 150 characters")
    private String title;

    private String description;

    @NotNull(message = "Status is required")
    private boolean status;

    private long createAt;
    private long updateAt;

//    private List<LessonRequest> lessons = new ArrayList<>();

}
