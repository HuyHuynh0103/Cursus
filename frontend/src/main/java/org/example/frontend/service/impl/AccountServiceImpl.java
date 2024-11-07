package org.example.frontend.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.frontend.model.request.LoginRequest;
import org.example.frontend.model.request.AccountRequest;
import org.example.frontend.model.response.AccountResponse;
import org.example.frontend.model.response.ApiResponse;
import org.example.frontend.model.response.AuthResponse;
import org.example.frontend.service.AccountService;
import org.example.frontend.util.ConstantUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.ByteArrayResource;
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
public class AccountServiceImpl implements AccountService {

    @Autowired
    private RestTemplate restTemplate;

    private final String API_URL_ACCOUNT = ConstantUtil.HOST_URL + "/api/accounts";

    @Override
    public ApiResponse login(LoginRequest loginRequest) {
        String apiUrl = ConstantUtil.HOST_URL + "/api/auth/login";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<LoginRequest> httpEntity = new HttpEntity<>(loginRequest, headers);

        try {
            ResponseEntity<ApiResponse<AuthResponse>> responseEntity = restTemplate.exchange(apiUrl, HttpMethod.POST, httpEntity, new ParameterizedTypeReference<>() {
            });

            return responseEntity.getBody();
        } catch (HttpClientErrorException ex) {
            return handleClientException(ex);
        }
    }

    @Override
    public ApiResponse<List<AccountResponse>> getAllAccounts(int currentPage, int size, String accessToken) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(API_URL_ACCOUNT).queryParam("currentPage", currentPage).queryParam("size", size);

        HttpHeaders headers = createAuthHeaders(accessToken);
        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<ApiResponse<List<AccountResponse>>> responseEntity = restTemplate.exchange(builder.toUriString(), HttpMethod.GET, entity, new ParameterizedTypeReference<>() {
            });

            return responseEntity.getBody();
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    @Override
    public ApiResponse updateAccount(AccountRequest accountRequest, String accessToken) {
        HttpHeaders headers = createAuthHeaders(accessToken);
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

        // Add file part if present
        if (accountRequest.getFile() != null && !accountRequest.getFile().isEmpty()) {
            // Create a temporary file
            File tempFile = new File(System.getProperty("java.io.tmpdir"), accountRequest.getFile().getOriginalFilename());
            try {
                // Transfer the file content to the temporary file
                accountRequest.getFile().transferTo(tempFile);
                body.add("file", new FileSystemResource(tempFile));
            } catch (IOException e) {
                e.printStackTrace();
                return null;
            }
        }

        // Add JSON part for account
        ObjectMapper objectMapper = new ObjectMapper();
        String accountJson;
        try {
            accountJson = objectMapper.writeValueAsString(accountRequest);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }

        // Create HttpEntity for the account JSON part
        HttpHeaders jsonHeaders = new HttpHeaders();
        jsonHeaders.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> accountEntity = new HttpEntity<>(accountJson, jsonHeaders);

        // Add account JSON part
        body.add("account", accountEntity);

        // Create the request entity with the multipart body and headers
        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        try {
            // Call the external API to update the account
            ResponseEntity<ApiResponse> responseEntity = restTemplate.exchange(
                    API_URL_ACCOUNT + "/id/" + accountRequest.getAccountId(),
                    HttpMethod.PUT,
                    requestEntity,
                    ApiResponse.class
            );

            return responseEntity.getBody();  // Return the API response
        } catch (HttpClientErrorException e) {
            // Handle client error (e.g., bad request, not found)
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
    public ApiResponse addAccount(AccountRequest accountRequest, String accessToken) {
        HttpHeaders headers = createAuthHeaders(accessToken);
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

        // Add file part if present
        if (accountRequest.getFile() != null && !accountRequest.getFile().isEmpty()) {
            File tempFile = new File(System.getProperty("java.io.tmpdir"), accountRequest.getFile().getOriginalFilename());
            try {
                accountRequest.getFile().transferTo(tempFile);
                body.add("file", new FileSystemResource(tempFile));
            } catch (IOException e) {
                e.printStackTrace();
                return null;
            }
        }

        // Add JSON part for account
        ObjectMapper objectMapper = new ObjectMapper();
        String accountJson;
        try {
            accountJson = objectMapper.writeValueAsString(accountRequest);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }

        // Create HttpEntity for the account JSON part with content type
        HttpHeaders jsonHeaders = new HttpHeaders();
        jsonHeaders.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> accountEntity = new HttpEntity<>(accountJson, jsonHeaders);

        body.add("account", accountEntity);
        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<ApiResponse> responseEntity = restTemplate.exchange(API_URL_ACCOUNT, HttpMethod.POST, requestEntity, ApiResponse.class);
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
    public ApiResponse requestResetPassword(String email) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(API_URL_ACCOUNT + "/request-reset-password").queryParam("email", email);

        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<ApiResponse> responseEntity = restTemplate.exchange(builder.toUriString(), HttpMethod.POST, entity, ApiResponse.class);
            return responseEntity.getBody();
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    @Override
    public ApiResponse resetPassword(String token, String newPassword) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, String> params = new HashMap<>();
        params.put("token", token);
        params.put("newPassword", newPassword);

        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(API_URL_ACCOUNT + "/reset-password").queryParam("token", token).queryParam("newPassword", newPassword);

        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<ApiResponse> responseEntity = restTemplate.exchange(builder.toUriString(), HttpMethod.POST, entity, ApiResponse.class);
            return responseEntity.getBody();
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    @Override
    public ApiResponse countAllAccounts(String accessToken) {
        HttpHeaders headers = createAuthHeaders(accessToken);
        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<ApiResponse> responseEntity = restTemplate.exchange(API_URL_ACCOUNT + "/count", HttpMethod.GET, entity, ApiResponse.class);

            return responseEntity.getBody();
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    @Override
    public ApiResponse getAccountById(Long accountId, String accessToken) {
        HttpHeaders headers = createAuthHeaders(accessToken);
        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<ApiResponse<AccountResponse>> responseEntity = restTemplate.exchange(API_URL_ACCOUNT + "/id/" + accountId, HttpMethod.GET, entity, new ParameterizedTypeReference<>() {
            });

            return responseEntity.getBody();
        } catch (Exception ex) {
            ex.printStackTrace();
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
