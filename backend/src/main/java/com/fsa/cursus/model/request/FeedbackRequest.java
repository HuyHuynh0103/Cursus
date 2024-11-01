package com.fsa.cursus.model.request;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FeedbackRequest {

    private Long feedbackId;
    private String feedbackDescription;
    private int feedbackRating;

    private Long courseId;
    private Long accountId;
}
