package com.hcl.assignment6.student.exception;

/**
 * Thrown when a PATCH request contains no updatable fields.
 */
public class InvalidPatchRequestException extends RuntimeException {

    public InvalidPatchRequestException(String message) {
        super(message);
    }
}
