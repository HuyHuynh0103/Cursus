package org.example.frontend.model.response;



import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
public class CourseResponse implements Serializable {

    private Long courseId;
    private String name;
    private String description;
    private String image;
    private MultipartFile file;
    private String summary;
    private int totalDuration;
    private double price;

    private Long teacherId;
    private List<ChapterResponse> chapters = new ArrayList<>();  // Danh sách chapters
    private Set<CategoryResponse> categories = new HashSet<>();

    private long createdAt;
    private long updatedAt;
    private String createdAtDateTime; // dd/MM/yyyy HH:mm:ss
    private String updatedAtDateTime; // dd/MM/yyyy HH:mm:ss
}
