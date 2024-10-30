package org.example.frontend.service.impl;

import org.example.frontend.model.request.LessonRequest;
import org.example.frontend.model.response.ApiResponse;
import org.example.frontend.model.response.LessonResponse;
import org.example.frontend.service.LessonService;
import org.example.frontend.util.ConstantUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class LessonServiceImpl implements LessonService {
    @Autowired
    private RestTemplate restTemplate;

    private String apiUrl = ConstantUtil.HOST_URL + "/api/lesson";

    @Override
    public ApiResponse<List<LessonResponse>> getAllLessons(int currentPage, int size) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("currentPage", currentPage);
            params.put("size", size);

            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(apiUrl);
            for (Map.Entry<String, Object> entry : params.entrySet()) {
                builder.queryParam(entry.getKey(), entry.getValue());
            }

            ResponseEntity<ApiResponse<List<LessonResponse>>> responseEntity = restTemplate.exchange(
                    builder.toUriString(),
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<>() {}
            );

            ApiResponse<List<LessonResponse>> apiResponse = responseEntity.getBody();
            if (apiResponse != null && apiResponse.getStatus().equals("SUCCESS")) {
                return apiResponse;
            }

            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public ApiResponse<LessonResponse> getLessonById(Long lessonId) {
        try {
            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(apiUrl + "/id/" + lessonId);

            ResponseEntity<ApiResponse<LessonResponse>> responseEntity = restTemplate.exchange(
                    builder.toUriString(),
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<>() {}
            );

            ApiResponse<LessonResponse> apiResponse = responseEntity.getBody();
            if (apiResponse != null && apiResponse.getStatus().equals("SUCCESS")) {
                return apiResponse;
            }

            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public ApiResponse<LessonResponse> createLesson(LessonRequest lessonRequest) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<LessonRequest> httpEntity = new HttpEntity<>(lessonRequest, headers);

            ResponseEntity<ApiResponse<LessonResponse>> responseEntity = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.POST,
                    httpEntity,
                    new ParameterizedTypeReference<>() {}
            );

            ApiResponse<LessonResponse> apiResponse = responseEntity.getBody();
            if (apiResponse != null && apiResponse.getStatus().equals("SUCCESS")) {
                return apiResponse;
            }

            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public ApiResponse<LessonResponse> updateLesson(Long lessonId, LessonRequest lessonRequest) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<LessonRequest> httpEntity = new HttpEntity<>(lessonRequest, headers);

            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(apiUrl + "/id/" + lessonId);

            ResponseEntity<ApiResponse<LessonResponse>> responseEntity = restTemplate.exchange(
                    builder.toUriString(),
                    HttpMethod.PUT,
                    httpEntity,
                    new ParameterizedTypeReference<>() {}
            );

            ApiResponse<LessonResponse> apiResponse = responseEntity.getBody();
            if (apiResponse != null && apiResponse.getStatus().equals("SUCCESS")) {
                return apiResponse;
            }

            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public ApiResponse deleteLesson(Long lessonId) {
        try {
            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(apiUrl + "/id/" + lessonId);

            ResponseEntity<ApiResponse<Void>> responseEntity = restTemplate.exchange(
                    builder.toUriString(),
                    HttpMethod.DELETE,
                    null,
                    new ParameterizedTypeReference<>() {}
            );

            ApiResponse<Void> apiResponse = responseEntity.getBody();
            if (apiResponse != null && apiResponse.getStatus().equals("SUCCESS")) {
                return apiResponse;
            }

            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }



}
