package org.example.frontend.model.response;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class LessonResponse implements Serializable {
    // Thông tin Bài học trả về
    private Long lessonId;
    private Long chapterId;
    private String title;
    private String content;
    private String video;
    private int duration;
    private boolean status;

}
