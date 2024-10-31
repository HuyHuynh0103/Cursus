package com.fsa.cursus.controller;


import com.fsa.cursus.model.entity.Account;
import com.fsa.cursus.model.entity.Course;
import com.fsa.cursus.model.entity.Feedback;
import com.fsa.cursus.model.mapper.FeedbackMapper;
import com.fsa.cursus.model.request.FeedbackRequest;
import com.fsa.cursus.model.response.ApiResponse;
import com.fsa.cursus.security.CustomUserDetails;
import com.fsa.cursus.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/feedbacks")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @Autowired
    private FeedbackMapper feedbackMapper;

    @GetMapping("/course-feedback/{courseId}")
    public ResponseEntity<ApiResponse> getCourseFeedback(@RequestParam(defaultValue = "1") Integer currentPage,
                                                         @RequestParam(defaultValue = "5") Integer size, Authentication authentication,
                                                         @PathVariable(value = "courseId", required = false) Long courseId) {
        CustomUserDetails customUserDetails = (CustomUserDetails) authentication.getPrincipal();
        Account account = customUserDetails.getAccount();

        Pageable pageable = PageRequest.of(currentPage - 1, size);
        Page<Feedback> feedbackPage = null;

        if (account.getRole().equals("ADMIN")) {
            feedbackPage = feedbackService.findAll(pageable);
        }else {
            feedbackPage = feedbackService.findFeedbackByCourse(courseId, pageable);
        }

        ApiResponse apiResponse = new ApiResponse();
        apiResponse.ok("ok", feedbackMapper.toFeedbackResponseList(feedbackPage.getContent()));
        apiResponse.setPaginationMetadata(feedbackPage.getTotalElements(),
                feedbackPage.getTotalPages(), feedbackPage.getNumber(), feedbackPage.getSize());
        return ResponseEntity.ok(apiResponse);
    }
    @PostMapping
    public ResponseEntity<ApiResponse> saveFeedback(@RequestBody FeedbackRequest feedbackRequest) {
        feedbackRequest.setCourseId(feedbackRequest.getCourseId());
        feedbackRequest.setAccountId(feedbackRequest.getAccountId());

        Feedback feedback = feedbackService.saveOrUpdate(feedbackRequest);

        ApiResponse apiResponse = new ApiResponse();

        apiResponse.ok("ok", feedbackMapper.toFeedbackResponse(feedback));

        return ResponseEntity.ok(apiResponse);
    }

    @PutMapping("/id/{feedbackId}")
    public ResponseEntity<ApiResponse> updateFeedback(@PathVariable("feedbackId") Long id, @RequestBody FeedbackRequest feedbackRequest) {
        ApiResponse apiResponse = new ApiResponse();

        Feedback feedback = feedbackService.findFeedbackById(id);
        if (feedback == null) {
            return ResponseEntity.notFound().build();
        }else {
            feedbackRequest.setFeedbackId(id);
            feedbackRequest.getAccountId();
            feedbackRequest.getCourseId();
            feedbackService.saveOrUpdate(feedbackRequest);

            apiResponse.ok("ok", feedbackMapper.toFeedbackResponse(feedback));
        }


        return ResponseEntity.ok(apiResponse);
    }
}
