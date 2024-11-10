package com.fsa.cursus.model.request;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class LessonRequest implements Serializable {
    // Bài học
    private Long lessonId;
    private Long chapterId;
    private Long courseId;

    private String title;
    private String content;
    private String video;
    private int duration;
    private boolean status;

    private long createAt;
    private long updateAt;


}
