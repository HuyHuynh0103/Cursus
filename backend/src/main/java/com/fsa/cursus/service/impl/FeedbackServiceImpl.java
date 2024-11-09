package com.fsa.cursus.service.Impl;

import com.fsa.cursus.model.entity.Account;
import com.fsa.cursus.model.entity.Course;
import com.fsa.cursus.model.entity.Feedback;
import com.fsa.cursus.model.request.FeedbackRequest;
import com.fsa.cursus.repository.FeedbackRepository;
import com.fsa.cursus.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FeedbackServiceImpl implements FeedbackService {

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Override
    public Feedback saveOrUpdate(FeedbackRequest feedbackRequest) {
        Course course = new Course(feedbackRequest.getCourseId());
        Account account = new Account(feedbackRequest.getAccountId());
        Feedback feedback = null;

        if (feedbackRequest.getFeedbackId() == 0) {
            feedback = new Feedback();
        } else {
            feedback = findFeedbackById(feedbackRequest.getFeedbackId());
        }

        feedback.setDescription(feedbackRequest.getFeedbackDescription());
        feedback.setRating(feedbackRequest.getFeedbackRating());
        feedback.setAccount(account);
        feedback.setCourse(course);

        return feedbackRepository.save(feedback);
    }

    @Override
    public Feedback findFeedbackById(Long feedbackId) {
        Optional<Feedback> feedback = feedbackRepository.findById(feedbackId);
        return feedback.orElse(null);
    }

    @Override
    public Page<Feedback> findAll(Pageable pageable) {
        return feedbackRepository.findAll(pageable) ;
    }

    @Override
    public Page<Feedback> findFeedbackByCourse(Long courseId, Pageable pageable) {
        return feedbackRepository.findAllByCourseCourseId(courseId, pageable);
    }

}
