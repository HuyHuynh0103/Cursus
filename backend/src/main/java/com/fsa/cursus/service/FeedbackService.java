package com.fsa.cursus.service;

import com.fsa.cursus.model.entity.Feedback;
import com.fsa.cursus.model.request.FeedbackRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


import java.util.List;

public interface FeedbackService {
    Feedback saveOrUpdate(FeedbackRequest feedbackRequest);
    Feedback findFeedbackById(Long id);
    Page<Feedback> findAll(Pageable pageable);
    Page<Feedback> findFeedbackByCourse(Long courseId, Pageable pageable);
}
