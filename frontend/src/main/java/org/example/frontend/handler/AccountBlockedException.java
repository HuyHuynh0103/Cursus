package org.example.frontend.handler;

public class AccountBlockedException extends RuntimeException {
    public AccountBlockedException(String message) {
        super(message);  // Pass the message to the base RuntimeException class
    }
}

