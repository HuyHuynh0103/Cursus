package org.example.frontend.model.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LessonRequest implements Serializable {
    // Bài học
    private Long lessonId;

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

    @NotNull(message = "Chapter ID is required")
    private Long chapterId;
//    private Long courseId;

    @JsonIgnore
    private MultipartFile file;
}
