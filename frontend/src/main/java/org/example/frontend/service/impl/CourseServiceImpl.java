package org.example.frontend.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.frontend.model.request.AccountRequest;
import org.example.frontend.model.request.CourseRequest;
import org.example.frontend.model.response.AccountResponse;
import org.example.frontend.model.response.ApiResponse;
import org.example.frontend.model.response.CourseResponse;
import org.example.frontend.service.CourseService;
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
import java.util.List;
@Service
public class CourseServiceImpl implements CourseService {

    @Autowired
    private RestTemplate restTemplate;

    private final String API_URL_COURSE = ConstantUtil.HOST_URL + "/api/courses";


    @Override
    public ApiResponse<List<CourseResponse>> getAllCourses(int currentPage, int pageSize, String accessToken) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(API_URL_COURSE).queryParam("currentPage", currentPage).queryParam("pageSize", pageSize);

        HttpHeaders httpHeaders = createAuthHeaders(accessToken);
        HttpEntity<String> httpEntity = new HttpEntity<>(httpHeaders);

        try{
            ResponseEntity<ApiResponse<List<CourseResponse>>> responseEntity = restTemplate.exchange(builder.toUriString(), HttpMethod.GET, httpEntity, new ParameterizedTypeReference<ApiResponse<List<CourseResponse>>>(){
            });

            return responseEntity.getBody();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public ApiResponse countAllCourses(String accessToken) {
        HttpHeaders httpHeaders = createAuthHeaders(accessToken);
        HttpEntity<String> httpEntity = new HttpEntity<>(httpHeaders);

        try {
            ResponseEntity<ApiResponse> responseEntity = restTemplate.exchange(API_URL_COURSE + "/countAllCourse", HttpMethod.GET, httpEntity, ApiResponse.class);

            return responseEntity.getBody();
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    @Override
    public ApiResponse countAllCoursesByAccount(String accessToken) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(API_URL_COURSE + "/countCourseByAccount");

        HttpHeaders httpHeaders = createAuthHeaders(accessToken);
        HttpEntity<String> httpEntity = new HttpEntity<>(httpHeaders);

        try {
            ResponseEntity<ApiResponse> responseEntity = restTemplate.exchange(builder.toUriString(), HttpMethod.GET, httpEntity, ApiResponse.class);

            return responseEntity.getBody();
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    @Override
    public ApiResponse getCourseById(Long id, String accessToken) {
        HttpHeaders httpHeaders = createAuthHeaders(accessToken);
        HttpEntity<String> httpEntity = new HttpEntity<>(httpHeaders);

        try{
            ResponseEntity<ApiResponse<CourseResponse>> responseEntity = restTemplate.exchange(API_URL_COURSE + "/detail/" + id, HttpMethod.GET, httpEntity, new ParameterizedTypeReference<>() {
            });

            return responseEntity.getBody();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public ApiResponse updateCourse(CourseRequest courseRequest, String accessToken) {
        HttpHeaders headers = createAuthHeaders(accessToken);
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

        // Add file part if present
        if (courseRequest.getFile() != null && !courseRequest.getFile().isEmpty()) {
            // Create a temporary file
            File tempFile = new File(System.getProperty("java.io.tmpdir"), courseRequest.getFile().getOriginalFilename());
            try {
                // Transfer the file content to the temporary file
                courseRequest.getFile().transferTo(tempFile);
                body.add("file", new FileSystemResource(tempFile));
            } catch (IOException e) {
                e.printStackTrace();
                return null;
            }
        }

        // Add JSON part for account
        ObjectMapper objectMapper = new ObjectMapper();
        String courseJson;
        try {
            courseJson = objectMapper.writeValueAsString(courseRequest);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
        // Create HttpEntity for the account JSON part
        HttpHeaders jsonHeaders = new HttpHeaders();
        jsonHeaders.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> courseEntity = new HttpEntity<>(courseJson, jsonHeaders);

        // Add account JSON part
        body.add("course", courseEntity);


        HttpEntity<MultiValueMap<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<ApiResponse> responseEntity = restTemplate.exchange(API_URL_COURSE + "/id/" + courseRequest.getCourseId(), HttpMethod.PUT, entity, ApiResponse.class);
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

    @Override
    public ApiResponse addCourse(CourseRequest courseRequest, String accessToken) {
        HttpHeaders headers = createAuthHeaders(accessToken);
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

        // Add file part if present
        if (courseRequest.getFile() != null && !courseRequest.getFile().isEmpty()) {
            // Create a temporary file
            File tempFile = new File(System.getProperty("java.io.tmpdir"), courseRequest.getFile().getOriginalFilename());
            try {
                // Transfer the file content to the temporary file
                courseRequest.getFile().transferTo(tempFile);
                body.add("file", new FileSystemResource(tempFile));
            } catch (IOException e) {
                e.printStackTrace();
                return null;
            }
        }

        // Add JSON part for account
        ObjectMapper objectMapper = new ObjectMapper();
        String courseJson;
        try {
            courseJson = objectMapper.writeValueAsString(courseRequest);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }

        // Create HttpEntity for the account JSON part with content type
        HttpHeaders jsonHeaders = new HttpHeaders();
        jsonHeaders.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> accountEntity = new HttpEntity<>(courseJson, jsonHeaders);

        // Add JSON entity to the body
        body.add("course", accountEntity);

        // Create the request entity with the multipart body and headers
        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<ApiResponse> responseEntity = restTemplate.exchange(API_URL_COURSE, HttpMethod.POST, requestEntity, ApiResponse.class);
            return responseEntity.getBody();
        }  catch (HttpClientErrorException e) {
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

    @Override
    public ApiResponse<List<CourseResponse>> getAllCoursesByAccount(int currentPage, int pageSize,String accessToken) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(API_URL_COURSE+"/account-courses").queryParam("currentPage", currentPage).queryParam("pageSize", pageSize);

        HttpHeaders httpHeaders = createAuthHeaders(accessToken);
        HttpEntity<String> httpEntity = new HttpEntity<>(httpHeaders);

        try{
            ResponseEntity<ApiResponse<List<CourseResponse>>> responseEntity = restTemplate.exchange(builder.toUriString(), HttpMethod.GET, httpEntity, new ParameterizedTypeReference<ApiResponse<List<CourseResponse>>>(){
            });

            return responseEntity.getBody();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // New fetchCourseDetails method
    @Override
    public ApiResponse fetchCourseDetails(Long courseId, String accessToken) {
        HttpHeaders headers = createAuthHeaders(accessToken);
        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<ApiResponse<CourseResponse>> response = restTemplate.exchange(
                    API_URL_COURSE + "/detail/" + courseId, HttpMethod.GET, entity, new ParameterizedTypeReference<ApiResponse<CourseResponse>>() {});
            return response.getBody();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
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
