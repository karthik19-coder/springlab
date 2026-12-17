package com.devconnect.DevConnect.exception;

/**
 * Exception thrown when a request payload or query parameter violates domain input rules.
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}

