package com.devconnect.DevConnect.exception;

/**
 * Thrown when creating or updating a resource violates a uniqueness or duplicate rule.
 */
public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}
