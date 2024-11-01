package org.example.frontend.model.response;


import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class CourseResponse {

    private Long courseId;
    private String name;
    private String description;
    private String image;
    private String summary;
    private int totalDuration;
    private double price;

    private Long teacherId;
    private List<ChapterResponse> chapters = new ArrayList<>();  // Danh sách chapters

}
