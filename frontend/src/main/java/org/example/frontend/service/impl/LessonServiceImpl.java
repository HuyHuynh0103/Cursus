package org.example.frontend.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.frontend.model.request.ChapterRequest;
import org.example.frontend.model.request.LessonRequest;
import org.example.frontend.model.response.ApiResponse;
import org.example.frontend.model.response.ChapterResponse;
import org.example.frontend.model.response.CourseResponse;
import org.example.frontend.model.response.LessonResponse;
import org.example.frontend.service.LessonService;
import org.example.frontend.util.ConstantUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class LessonServiceImpl implements LessonService {
    @Autowired
    private RestTemplate restTemplate;

    private final String API_URL_LESSON = ConstantUtil.HOST_URL + "/api/lessons";


    // Get lesson by lesson ID
    @Override
    public ApiResponse<LessonResponse> getLessonById(Long lessonId, String accessToken) {
        HttpHeaders httpHeaders = createAuthHeaders(accessToken);
        HttpEntity<String> httpEntity = new HttpEntity<>(httpHeaders);

        try {
            ResponseEntity<ApiResponse<LessonResponse>> responseEntity = restTemplate.exchange(
                    API_URL_LESSON + "/" + lessonId, HttpMethod.GET, httpEntity, new ParameterizedTypeReference<>() {});
            return responseEntity.getBody();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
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

    // Create a lesson
    @Override
    public ApiResponse createLesson(LessonRequest lessonRequest, String accessToken) {
        HttpHeaders headers = createAuthHeaders(accessToken);
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

        // Add file part if present
        if (lessonRequest.getFile() != null && !lessonRequest.getFile().isEmpty()) {
            // Create a temporary file
            File tempFile = new File(System.getProperty("java.io.tmpdir"), lessonRequest.getFile().getOriginalFilename());
            try {
                // Transfer the file content to the temporary file
                lessonRequest.getFile().transferTo(tempFile);
                body.add("file", new FileSystemResource(tempFile));
            } catch (IOException e) {
                e.printStackTrace();
                return null;
            }
        }

        // Add JSON part for lesson
        ObjectMapper objectMapper = new ObjectMapper();
        String lessonJson;
        try {
            lessonJson = objectMapper.writeValueAsString(lessonRequest);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }

        // Create HttpEntity for the lesson JSON part
        HttpHeaders jsonHeaders = new HttpHeaders();
        jsonHeaders.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> lessonEntity = new HttpEntity<>(lessonJson, jsonHeaders);

        // Add lesson JSON part
        body.add("lesson", lessonEntity);

        // Create the request entity with the multipart body and headers
        HttpEntity<MultiValueMap<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<ApiResponse> responseEntity = restTemplate.exchange(
                    API_URL_LESSON + "/chapter/" + lessonRequest.getChapterId(),
                    HttpMethod.POST,
                    entity,
                    ApiResponse.class);
            return responseEntity.getBody();
        } catch (HttpClientErrorException e) {
            // Parse response body to get the error details
            try {
                ApiResponse errorResponse = objectMapper.readValue(e.getResponseBodyAsString(), ApiResponse.class);
                return errorResponse;
            } catch (IOException ioException) {
                ioException.printStackTrace();
                return null;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    // Update a lesson by lesson ID
    @Override
    public ApiResponse updateLesson(LessonRequest lessonRequest, String accessToken) {
        HttpHeaders headers = createAuthHeaders(accessToken);
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

        //Add file part if present
        if (lessonRequest.getFile() != null && !lessonRequest.getFile().isEmpty()) {
            // Create a temporary file
            File tempFile = new File(System.getProperty("java.io.tmpdir"), lessonRequest.getFile().getOriginalFilename());
            try {
                // Transfer the file content to the temporary file
                lessonRequest.getFile().transferTo(tempFile);
                body.add("file", new FileSystemResource(tempFile));
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        // Add JSON part for lesson
        ObjectMapper objectMapper = new ObjectMapper();
        String lessonJson;
        try {
            lessonJson = objectMapper.writeValueAsString(lessonRequest);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

        // Create HttpEntity for the lesson JSON part
        HttpHeaders jsonHeaders = new HttpHeaders();
        jsonHeaders.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> lessonEntity = new HttpEntity<>(lessonJson, jsonHeaders);

        // Add lesson JSON part
        body.add("lesson", lessonEntity);

        HttpEntity<MultiValueMap<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<ApiResponse> responseEntity = restTemplate.exchange(
                    API_URL_LESSON + "/" + lessonRequest.getLessonId(),
                    HttpMethod.PUT,
                    entity,
                    ApiResponse.class);
            return responseEntity.getBody();
        } catch (HttpClientErrorException e) {
            // Parse response body to get the error details
            try {
                ApiResponse errorResponse = objectMapper.readValue(e.getResponseBodyAsString(), ApiResponse.class);
                return errorResponse;
            } catch (IOException ioException) {
                ioException.printStackTrace();
                return null;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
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
