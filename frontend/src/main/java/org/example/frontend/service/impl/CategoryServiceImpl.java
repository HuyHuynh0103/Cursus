package org.example.frontend.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.frontend.model.request.CategoryRequest;

import org.example.frontend.model.request.CourseRequest;
import org.example.frontend.model.response.ApiResponse;
import org.example.frontend.model.response.CategoryResponse;

import org.example.frontend.service.CategoryService;
import org.example.frontend.util.ConstantUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import org.springframework.http.*;
import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {


    @Autowired
    private RestTemplate restTemplate;

    private final String API_URL_CATEGORY = ConstantUtil.HOST_URL + "/api/categories";


    @Override
    public ApiResponse<List<CategoryResponse>> getAllCategories(int currentPage, int pageSize, String accessToken) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(API_URL_CATEGORY + "/list").queryParam("currentPage", currentPage).queryParam("pageSize", pageSize);

        HttpHeaders httpHeaders = createAuthHeaders(accessToken);
        HttpEntity<String> httpEntity = new HttpEntity<>(httpHeaders);

        try{
            ResponseEntity<ApiResponse<List<CategoryResponse>>> responseEntity = restTemplate.exchange(builder.toUriString(), HttpMethod.GET, httpEntity, new ParameterizedTypeReference<ApiResponse<List<CategoryResponse>>>(){
            });

            return responseEntity.getBody();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }



    @Override
    public ApiResponse countAllCategories(String accessToken) {
        HttpHeaders httpHeaders = createAuthHeaders(accessToken);
        HttpEntity<String> httpEntity = new HttpEntity<>(httpHeaders);

        try {
            ResponseEntity<ApiResponse> responseEntity = restTemplate.exchange(API_URL_CATEGORY + "/count", HttpMethod.GET, httpEntity, ApiResponse.class);

            return responseEntity.getBody();
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    @Override
    public ApiResponse getCategoryById(Long id, String accessToken) {
        HttpHeaders httpHeaders = createAuthHeaders(accessToken);
        HttpEntity<String> httpEntity = new HttpEntity<>(httpHeaders);

        try{
            ResponseEntity<ApiResponse<CategoryResponse>> responseEntity = restTemplate.exchange(API_URL_CATEGORY + "/detail/" + id, HttpMethod.GET, httpEntity, new ParameterizedTypeReference<>() {
            });

            return responseEntity.getBody();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public ApiResponse updateCategory(CategoryRequest categoryRequest, String accessToken) {
        HttpHeaders headers = createAuthHeaders(accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<CategoryRequest> entity = new HttpEntity<>(categoryRequest, headers);

        try {
            ResponseEntity<ApiResponse> responseEntity = restTemplate.exchange(API_URL_CATEGORY + "/id/" + categoryRequest.getCategoryId(), HttpMethod.PUT, entity, ApiResponse.class);
            return responseEntity.getBody();
        }  catch (HttpClientErrorException ex) {
            try {
                if (ex.getStatusCode() != HttpStatus.OK) {
                    ObjectMapper objectMapper = new ObjectMapper();
                    ApiResponse apiResponse = objectMapper.readValue(ex.getResponseBodyAsString(), ApiResponse.class);
                    return apiResponse;
                }
            } catch (Exception e) {
                return null;
            }
        }

        return null;
    }


    @Override
    public ApiResponse addCategory(CategoryRequest categoryRequest, String accessToken) {
        HttpHeaders headers = createAuthHeaders(accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<CategoryRequest> entity = new HttpEntity<>(categoryRequest, headers);

        try {
            ResponseEntity<ApiResponse> responseEntity = restTemplate.exchange(API_URL_CATEGORY, HttpMethod.POST, entity, ApiResponse.class);

            return responseEntity.getBody();


        } catch (HttpClientErrorException ex) {
            try {
                if (ex.getStatusCode() != HttpStatus.OK) {
                    ObjectMapper objectMapper = new ObjectMapper();
                    ApiResponse apiResponse = objectMapper.readValue(ex.getResponseBodyAsString(), ApiResponse.class);
                    return apiResponse;
                }
            } catch (Exception e) {
                return null;
            }
        }

        return null;
    }


    @Override
    public ApiResponse getAll(String accessToken) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(API_URL_CATEGORY + "/all");
        HttpHeaders httpHeaders = createAuthHeaders(accessToken);
        HttpEntity<String> httpEntity = new HttpEntity<>(httpHeaders);
        try{
            ResponseEntity<ApiResponse<List<CategoryResponse>>> responseEntity = restTemplate.exchange(builder.toUriString(), HttpMethod.GET, httpEntity, new ParameterizedTypeReference<ApiResponse<List<CategoryResponse>>>(){
            });

            return responseEntity.getBody();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public ApiResponse getAllByCourse(CourseRequest courseRequest, String accessToken) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(API_URL_CATEGORY + "/all");
        return null;
    }


    private HttpHeaders createAuthHeaders(String accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + accessToken);
        return headers;
    }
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
