package org.example.frontend.model.response;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class ChapterResponse implements Serializable {
    private Long chapterId;
    private String title;
    private String description;
    private Long courseId;
    private List<LessonResponse> lessons = new ArrayList<>();

}
