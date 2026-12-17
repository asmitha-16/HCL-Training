package com.hcl.assignment6.student.exception;

/**
 * Thrown when a requested student resource does not exist.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
