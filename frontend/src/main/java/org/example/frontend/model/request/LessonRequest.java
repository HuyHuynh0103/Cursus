package org.example.frontend.model.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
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

    private String title;
    private String content;
    private String video;

    private int duration;
    private boolean status;

    private Long chapterId;
//    private Long courseId;

    @JsonIgnore
    private MultipartFile file;
}
