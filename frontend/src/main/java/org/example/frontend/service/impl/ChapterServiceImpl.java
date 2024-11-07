package org.example.frontend.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.frontend.model.request.ChapterRequest;
import org.example.frontend.model.response.ApiResponse;
import org.example.frontend.model.response.ChapterResponse;
import org.example.frontend.model.response.CourseResponse;
import org.example.frontend.service.ChapterService;
import org.example.frontend.util.ConstantUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;


import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ChapterServiceImpl implements ChapterService {
    @Autowired
    private RestTemplate restTemplate;

    // API URL được lấy từ hằng số được định nghĩa trong ConstantUtil
    private final String API_URL_CHAPTER = ConstantUtil.HOST_URL + "/api/chapters";

    // Get all chapters with pagination and access token
    @Override
    public ApiResponse<List<ChapterResponse>> getAllChapters(int currentPage, int size, String accessToken) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(API_URL_CHAPTER)
                .queryParam("currentPage", currentPage)
                .queryParam("size", size);

        HttpHeaders httpHeaders = createAuthHeaders(accessToken);
        HttpEntity<String> httpEntity = new HttpEntity<>(httpHeaders);

        try {
            ResponseEntity<ApiResponse<List<ChapterResponse>>> responseEntity = restTemplate.exchange(
                    builder.toUriString(), HttpMethod.GET, httpEntity, new ParameterizedTypeReference<ApiResponse<List<ChapterResponse>>>() {});
            return responseEntity.getBody();
        } catch (HttpClientErrorException ex) {
            ex.printStackTrace();
            return null;
        }
    }

    // Get chapter by ID with access token
    @Override
    public ApiResponse<ChapterResponse> getChapterById(Long chapterId, String accessToken) {
        HttpHeaders httpHeaders = createAuthHeaders(accessToken);
        HttpEntity<String> httpEntity = new HttpEntity<>(httpHeaders);

        try {
            ResponseEntity<ApiResponse<ChapterResponse>> responseEntity = restTemplate.exchange(
                    API_URL_CHAPTER + "/" + chapterId, HttpMethod.GET, httpEntity, new ParameterizedTypeReference<>() {});
            return responseEntity.getBody();
        } catch (HttpClientErrorException ex) {
            ex.printStackTrace();
            return null;
        }
    }


    // Create a new chapter with access token
    @Override
    public ApiResponse<ChapterResponse> createChapter(ChapterRequest chapterRequest, String accessToken) {
        HttpHeaders headers = createAuthHeaders(accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<ChapterRequest> entity = new HttpEntity<>(chapterRequest, headers);

        return restTemplate.exchange(
                ConstantUtil.HOST_URL + "/api/chapters/save",
                HttpMethod.POST,
                entity,
                new ParameterizedTypeReference<ApiResponse<ChapterResponse>>() {}
        ).getBody();
    }

    // Update chapter with access token
    @Override
    public ApiResponse<ChapterResponse> updateChapter(ChapterRequest chapterRequest, String accessToken) {
        HttpHeaders headers = createAuthHeaders(accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<ChapterRequest> entity = new HttpEntity<>(chapterRequest, headers);

        return restTemplate.exchange(
                ConstantUtil.HOST_URL + "/api/chapters/save",
                HttpMethod.POST,
                entity,
                new ParameterizedTypeReference<ApiResponse<ChapterResponse>>() {}
        ).getBody();
    }



    // Get chapters by course ID with pagination and access token
    @Override
    public ApiResponse<List<ChapterResponse>> getChaptersByCourseId(Long courseId, int currentPage, int size, String accessToken) {
        String url = API_URL_CHAPTER + "/course";

        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(url)
                .queryParam("courseId", courseId)
                .queryParam("currentPage", currentPage)
                .queryParam("size", size);

        HttpEntity<String> httpEntity = new HttpEntity<>(createAuthHeaders(accessToken));
        ResponseEntity<ApiResponse<List<ChapterResponse>>> responseEntity =
                restTemplate.exchange(builder.toUriString(),
                        HttpMethod.GET,
                        httpEntity,
                        new ParameterizedTypeReference<ApiResponse<List<ChapterResponse>>>() {});

        return responseEntity.getBody();
    }

    @Override
    public ApiResponse<ChapterResponse> saveChapterByCourseId(Long courseId, ChapterRequest chapterRequest, String accessToken) {
        HttpHeaders headers = createAuthHeaders(accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<ChapterRequest> entity = new HttpEntity<>(chapterRequest, headers);

        try {
            ResponseEntity<ApiResponse<ChapterResponse>> responseEntity = restTemplate.exchange(
                    API_URL_CHAPTER + "/course/" + courseId,
                    HttpMethod.POST,
                    entity,
                    new ParameterizedTypeReference<ApiResponse<ChapterResponse>>() {}
            );

            return responseEntity.getBody();
        } catch (HttpClientErrorException ex) {
            return handleClientException(ex);
        }
    }

    // Delete chapter with access token
    @Override
    public ApiResponse<Void> deleteChapter(Long chapterId, String accessToken) {
        HttpHeaders headers = createAuthHeaders(accessToken);
        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<ApiResponse> responseEntity = restTemplate.exchange(
                    API_URL_CHAPTER + "/delete/" + chapterId, HttpMethod.DELETE, entity, ApiResponse.class);
            return responseEntity.getBody();
        } catch (HttpClientErrorException ex) {
            return handleClientException(ex);
        }
    }

    // New fetchCourseDetails method
    @Override
    public ApiResponse fetchChapterDetails(Long chapterId, String accessToken) {
        HttpHeaders headers = createAuthHeaders(accessToken);
        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<ApiResponse<ChapterResponse>> response = restTemplate.exchange(
                    API_URL_CHAPTER + "/" + chapterId, HttpMethod.GET, entity, new ParameterizedTypeReference<ApiResponse<ChapterResponse>>() {});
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
