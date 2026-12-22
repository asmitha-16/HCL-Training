package com.campus.lostandfound.api.exception;

import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * NFR-13 compliant uniform RFC 7807 ProblemDetail handler (type, title, status, detail, errors[]).
 * Stack traces are never exposed to clients.
 */
@RestControllerAdvice
public class GlobalProblemDetailAdvice {

    public record FieldErrorDetail(String field, String message, Object rejectedValue) {}

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleDtoValidation(MethodArgumentNotValidException ex) {
        List<FieldErrorDetail> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> new FieldErrorDetail(fe.getField(), fe.getDefaultMessage(), fe.getRejectedValue()))
                .toList();
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Input validation failed for request payload");
        pd.setType(URI.create("https://campus.lostandfound.edu/errors/validation-failed"));
        pd.setTitle("Validation Failed");
        pd.setProperty("timestamp", Instant.now());
        pd.setProperty("errors", errors);
        return pd;
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolation(ConstraintViolationException ex) {
        List<FieldErrorDetail> errors = ex.getConstraintViolations().stream()
                .map(cv -> new FieldErrorDetail(cv.getPropertyPath().toString(), cv.getMessage(), cv.getInvalidValue()))
                .toList();
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Parameter constraint violation");
        pd.setType(URI.create("https://campus.lostandfound.edu/errors/constraint-violation"));
        pd.setTitle("Constraint Violation");
        pd.setProperty("timestamp", Instant.now());
        pd.setProperty("errors", errors);
        return pd;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadableBody(HttpMessageNotReadableException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Malformed JSON or invalid field type");
        pd.setType(URI.create("https://campus.lostandfound.edu/errors/malformed-json"));
        pd.setTitle("Malformed Request Body");
        pd.setProperty("timestamp", Instant.now());
        pd.setProperty("errors", List.of(new FieldErrorDetail("body", "Could not parse JSON payload", null)));
        return pd;
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ProblemDetail handleNotFound(NoSuchElementException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        pd.setType(URI.create("https://campus.lostandfound.edu/errors/resource-not-found"));
        pd.setTitle("Resource Not Found");
        pd.setProperty("timestamp", Instant.now());
        pd.setProperty("errors", List.of(new FieldErrorDetail("id", ex.getMessage(), null)));
        return pd;
    }

    @ExceptionHandler(IllegalStateException.class)
    public ProblemDetail handleConflict(IllegalStateException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        pd.setType(URI.create("https://campus.lostandfound.edu/errors/business-conflict"));
        pd.setTitle("Conflict / Business Rule Violation");
        pd.setProperty("timestamp", Instant.now());
        pd.setProperty("errors", List.of(new FieldErrorDetail("state", ex.getMessage(), null)));
        return pd;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleDomainRule(IllegalArgumentException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage());
        pd.setType(URI.create("https://campus.lostandfound.edu/errors/unprocessable-entity"));
        pd.setTitle("Domain Validation Error");
        pd.setProperty("timestamp", Instant.now());
        pd.setProperty("errors", List.of(new FieldErrorDetail("rule", ex.getMessage(), null)));
        return pd;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGenericError(Exception ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected internal error occurred");
        pd.setType(URI.create("https://campus.lostandfound.edu/errors/internal-error"));
        pd.setTitle("Internal Server Error");
        pd.setProperty("timestamp", Instant.now());
        pd.setProperty("errors", List.of(new FieldErrorDetail("server", "Internal error; contact campus support", null)));
        return pd;
    }
}
