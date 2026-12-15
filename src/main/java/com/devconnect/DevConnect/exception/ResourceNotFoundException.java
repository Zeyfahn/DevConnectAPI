package com.devconnect.DevConnect.exception;

/**
 * Thrown when a requested entity or referenced relationship ID cannot be found.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
