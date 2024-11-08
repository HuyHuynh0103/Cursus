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
    private String content;
    private boolean status;

    private long createdAt;
    private long updatedAt;
    private String createdAtDateTime; // dd/MM/yyyy HH:mm:ss
    private String updatedAtDateTime; // dd/MM/yyyy HH:mm:ss

    private Long courseId;
}
