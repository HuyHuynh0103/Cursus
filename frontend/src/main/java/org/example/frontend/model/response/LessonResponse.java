package org.example.frontend.model.response;

import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.io.Serializable;

@Getter
@Setter
public class LessonResponse implements Serializable {
    // Thông tin Bài học trả về
    private Long lessonId;
    private Long chapterId;
    private Long courseId;

    private String title;
    private String content;
    private String video;
    private MultipartFile file;

    private int duration;
    private boolean status;

    private long createdAt;
    private long updatedAt;
    private String createdAtDateTime; // dd/MM/yyyy HH:mm:ss
    private String updatedAtDateTime; // dd/MM/yyyy HH:mm:ss

}
