package org.example.frontend.handler;

import javassist.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.client.HttpClientErrorException;

@ControllerAdvice
public class GlobalExceptionHandler {

    private void logException(Exception ex) {
        System.out.println("Exception: " + ex.getMessage());
        ex.printStackTrace(); // Log the full stack trace for debugging
    }

    // Generic exception handler for unexpected issues
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleGenericException(Exception ex) {
        logException(ex);
        return "error"; // Return the view name for the internal server error
    }

    // Handle 404 Not Found errors
    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFoundException(NotFoundException ex) {
        logException(ex);
        return "error"; // Return the view name for the not found error
    }

    // Handle blocked account exception (custom exception)
    @ExceptionHandler(AccountBlockedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleBlockedAccountException(AccountBlockedException ex) {
        logException(ex);
        return "access-banned"; // Return the view name for the forbidden (blocked account) error
    }

    // Handle forbidden errors for other cases (e.g., blocked account)
    @ExceptionHandler(HttpClientErrorException.Forbidden.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleHttpClientErrorExceptionForbidden(HttpClientErrorException.Forbidden ex) {
        logException(ex);
        return "access-banned"; // Return the view name for the forbidden error (access-banned page)
    }
}
