package com.hcl.assignment6.student.exception;

/**
 * Thrown when a student code or email conflicts with an existing record.
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
