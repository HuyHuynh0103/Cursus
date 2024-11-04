package org.example.frontend.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.frontend.model.request.ChapterRequest;
import org.example.frontend.model.request.LessonRequest;
import org.example.frontend.model.response.ApiResponse;
import org.example.frontend.model.response.ChapterResponse;
import org.example.frontend.model.response.LessonResponse;
import org.example.frontend.service.LessonService;
import org.example.frontend.util.ConstantUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class LessonServiceImpl implements LessonService {
    @Autowired
    private RestTemplate restTemplate;

    private final String API_URL_LESSON = ConstantUtil.HOST_URL + "/api/lessons";

    // Get all lessons with pagination
    @Override
    public ApiResponse<List<LessonResponse>> getAllLessons(int currentPage, int size, String accessToken) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(API_URL_LESSON)
                .queryParam("currentPage", currentPage)
                .queryParam("size", size);

        HttpHeaders httpHeaders = createAuthHeaders(accessToken);
        HttpEntity<String> httpEntity = new HttpEntity<>(httpHeaders);

        try {
            ResponseEntity<ApiResponse<List<LessonResponse>>> responseEntity = restTemplate.exchange(
                    builder.toUriString(), HttpMethod.GET, httpEntity, new ParameterizedTypeReference<ApiResponse<List<LessonResponse>>>() {});
            return responseEntity.getBody();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // Get lesson by lesson ID
    @Override
    public ApiResponse<LessonResponse> getLessonById(Long lessonId, String accessToken) {
        HttpHeaders httpHeaders = createAuthHeaders(accessToken);
        HttpEntity<String> httpEntity = new HttpEntity<>(httpHeaders);

        try {
            ResponseEntity<ApiResponse<LessonResponse>> responseEntity = restTemplate.exchange(
                    API_URL_LESSON + "/detail" +"/" + lessonId, HttpMethod.GET, httpEntity, new ParameterizedTypeReference<>() {});
            return responseEntity.getBody();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }


    // Create a lesson
    @Override
    public ApiResponse<LessonResponse> createLesson(LessonRequest lessonRequest, String accessToken) {
        HttpHeaders headers = createAuthHeaders(accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<LessonRequest> entity = new HttpEntity<>(lessonRequest, headers);

        return restTemplate.exchange(
                ConstantUtil.HOST_URL + "/api/lessons/save",
                HttpMethod.POST,
                entity,
                new ParameterizedTypeReference<ApiResponse<LessonResponse>>() {}
        ).getBody();
    }


    // Update a lesson by lesson ID
    @Override
    public ApiResponse<LessonResponse> updateLesson(LessonRequest lessonRequest, String accessToken) {
        HttpHeaders headers = createAuthHeaders(accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<LessonRequest> entity = new HttpEntity<>(lessonRequest, headers);

        return restTemplate.exchange(
                ConstantUtil.HOST_URL + "/api/lessons/save",
                HttpMethod.POST,
                entity,
                new ParameterizedTypeReference<ApiResponse<LessonResponse>>() {}
        ).getBody();
    }

    // Get lessons by chapter ID
    @Override
    public ApiResponse<List<LessonResponse>> getLessonsByChapterId(Long chapterId, int currentPage, int size, String accessToken) {
        String url = API_URL_LESSON + "/chapter";

        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(url)
                .queryParam("chapterId", chapterId)
                .queryParam("currentPage", currentPage)
                .queryParam("size", size);

        HttpEntity<String> httpEntity = new HttpEntity<>(createAuthHeaders(accessToken));
        ResponseEntity<ApiResponse<List<LessonResponse>>> responseEntity =
                restTemplate.exchange(builder.toUriString(),
                        HttpMethod.GET,
                        httpEntity,
                        new ParameterizedTypeReference<ApiResponse<List<LessonResponse>>>() {});

        return responseEntity.getBody();
    }


    @Override
    public ApiResponse<LessonResponse> saveLessonByChapterId(Long chapterId, LessonRequest lessonRequest, String accessToken) {
        HttpHeaders headers = createAuthHeaders(accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<LessonRequest> entity = new HttpEntity<>(lessonRequest, headers);

        try {
            ResponseEntity<ApiResponse<LessonResponse>> responseEntity = restTemplate.exchange(
                    API_URL_LESSON + "/chapter/" + chapterId,
                    HttpMethod.POST,
                    entity,
                    new ParameterizedTypeReference<ApiResponse<LessonResponse>>() {}
            );

            return responseEntity.getBody();
        } catch (HttpClientErrorException ex) {
            return handleClientException(ex);
        }
    }


            // Delete a lesson by lesson ID
    @Override
    public ApiResponse<Void> deleteLesson(Long lessonId, String accessToken) {
        HttpHeaders headers = createAuthHeaders(accessToken);
        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<ApiResponse<Void>> response = restTemplate.exchange(
                    API_URL_LESSON + "/delete" + lessonId, HttpMethod.DELETE, entity, new ParameterizedTypeReference<>() {});
            return response.getBody();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // Helper method to create headers with authorization
    private HttpHeaders createAuthHeaders(String accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + accessToken);
        return headers;
    }

    // Handle client exceptions and convert response to ApiResponse
    private ApiResponse handleClientException(HttpClientErrorException ex) {
        try {
            if (ex.getStatusCode() != HttpStatus.OK) {
                ObjectMapper objectMapper = new ObjectMapper();
                return objectMapper.readValue(ex.getResponseBodyAsString(), ApiResponse.class);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

}
