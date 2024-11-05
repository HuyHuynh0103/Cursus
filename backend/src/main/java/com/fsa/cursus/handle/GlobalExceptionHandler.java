package com.fsa.cursus.handle;

import com.fsa.cursus.exception.DataNotFoundException;
import com.fsa.cursus.exception.InvalidTokenException;
import com.fsa.cursus.model.response.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
public class GlobalExceptionHandler {

    private ApiResponse createApiResponse(String errorMessage) {
        ApiResponse apiResponse = new ApiResponse();
        apiResponse.error(errorMessage);
        return apiResponse;
    }

    private void logException(Exception ex) {
        System.out.println("Exception: " + ex.getMessage());
    }

    @ExceptionHandler({Exception.class, RuntimeException.class})
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ResponseBody
    public ApiResponse handleGeneralException(Exception ex) {
        logException(ex);
        return createApiResponse("Internal Server Error");
    }

    @ExceptionHandler(BadCredentialsException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ResponseBody
    public ApiResponse handleBadCredentialsException(BadCredentialsException ex) {
        logException(ex);
        return createApiResponse("Bad credentials");
    }

    @ExceptionHandler({InvalidTokenException.class, AccessDeniedException.class})
    @ResponseStatus(HttpStatus.FORBIDDEN)
    @ResponseBody
    public ApiResponse handleInvalidTokenException(InvalidTokenException ex) {
        logException(ex);
        return createApiResponse("Forbidden");
    }

    @ExceptionHandler(DataNotFoundException.class)
    public ResponseEntity<ApiResponse> handleDataNotFoundException(DataNotFoundException ex) {
        logException(ex);
        ApiResponse apiResponse = new ApiResponse();
        apiResponse.setMessage(ex.getMessage());
        return new ResponseEntity<>(apiResponse, HttpStatus.NOT_FOUND);
    }
}
