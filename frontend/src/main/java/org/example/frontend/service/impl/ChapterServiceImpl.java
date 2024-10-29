package org.example.frontend.service.impl;

import org.example.frontend.model.request.ChapterRequest;
import org.example.frontend.model.response.ApiResponse;
import org.example.frontend.model.response.ChapterResponse;
import org.example.frontend.service.ChapterService;
import org.example.frontend.util.ConstantUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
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

    private String apiUrl = ConstantUtil.HOST_URL + "/api/chapter";

    @Override
    public ApiResponse<List<ChapterResponse>> getAllChapters(int currentPage, int size) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("currentPage", currentPage);
            params.put("size", size);

            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(apiUrl);
            for (Map.Entry<String, Object> entry : params.entrySet()) {
                builder.queryParam(entry.getKey(), entry.getValue());
            }

            ResponseEntity<ApiResponse<List<ChapterResponse>>> responseEntity = restTemplate.exchange(
                    builder.toUriString(),
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<>() {}
            );

            ApiResponse<List<ChapterResponse>> apiResponse = responseEntity.getBody();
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
    public ApiResponse<ChapterResponse> getChapterById(Long chapterId) {
        try {
            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(apiUrl + "/id/" + chapterId);

            ResponseEntity<ApiResponse<ChapterResponse>> responseEntity = restTemplate.exchange(
                    builder.toUriString(),
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<>() {}
            );

            ApiResponse<ChapterResponse> apiResponse = responseEntity.getBody();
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
    public ApiResponse<ChapterResponse> createChapter(ChapterRequest chapterRequest) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<ChapterRequest> httpEntity = new HttpEntity<>(chapterRequest, headers);

            ResponseEntity<ApiResponse<ChapterResponse>> responseEntity = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.POST,
                    httpEntity,
                    new ParameterizedTypeReference<>() {}
            );

            ApiResponse<ChapterResponse> apiResponse = responseEntity.getBody();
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
    public ApiResponse<ChapterResponse> updateChapter(Long chapterId, ChapterRequest chapterRequest) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<ChapterRequest> httpEntity = new HttpEntity<>(chapterRequest, headers);

            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(apiUrl + "/id/" + chapterId);

            ResponseEntity<ApiResponse<ChapterResponse>> responseEntity = restTemplate.exchange(
                    builder.toUriString(),
                    HttpMethod.PUT,
                    httpEntity,
                    new ParameterizedTypeReference<>() {}
            );

            ApiResponse<ChapterResponse> apiResponse = responseEntity.getBody();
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
    public ApiResponse deleteChapter(Long chapterId) {
        try {
            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(apiUrl + "/id/" + chapterId);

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
