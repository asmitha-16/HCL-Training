package com.campus.lostandfound.item.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

@RestControllerAdvice
public class GlobalItemExceptionHandler {

    public record FieldErrorItem(String field, String message, Object rejectedValue) {}

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<FieldErrorItem> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> new FieldErrorItem(fe.getField(), fe.getDefaultMessage(), fe.getRejectedValue()))
                .toList();
        return build(HttpStatus.BAD_REQUEST, "validation-failed", "Validation Failed",
                "Input validation failed for request payload", request, errors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleMalformedJson(HttpMessageNotReadableException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, "malformed-request", "Malformed Request Body",
                "Request JSON could not be parsed or contains an invalid field type", request,
                List.of(new FieldErrorItem("body", "Invalid JSON syntax or field format", null)));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        String msg = "Invalid value for parameter '" + ex.getName() + "'";
        return build(HttpStatus.BAD_REQUEST, "invalid-parameter", "Invalid Parameter", msg, request,
                List.of(new FieldErrorItem(ex.getName(), msg, ex.getValue())));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleBadArgument(IllegalArgumentException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, "bad-request", "Bad Request", ex.getMessage(), request,
                List.of(new FieldErrorItem("request", ex.getMessage(), null)));
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ProblemDetail handleNotFound(NoSuchElementException ex, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, "resource-not-found", "Resource Not Found", ex.getMessage(), request,
                List.of(new FieldErrorItem("id", ex.getMessage(), null)));
    }

    @ExceptionHandler({IllegalStateException.class, ObjectOptimisticLockingFailureException.class, DataIntegrityViolationException.class})
    public ProblemDetail handleConflict(Exception ex, HttpServletRequest request) {
        String detail = ex instanceof ObjectOptimisticLockingFailureException
                ? "Resource was modified concurrently; please retry with the latest version"
                : ex instanceof DataIntegrityViolationException
                ? "Operation violates a database integrity constraint"
                : ex.getMessage();
        return build(HttpStatus.CONFLICT, "resource-conflict", "Resource Conflict", detail, request,
                List.of(new FieldErrorItem("state", detail, null)));
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex, HttpServletRequest request) {
        // NFR-13: never leak internal stack traces or exception class details to API consumers
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "internal-error", "Internal Server Error",
                "An unexpected error occurred while processing the request", request, List.of());
    }

    private ProblemDetail build(HttpStatus status, String slug, String title, String detail,
                                HttpServletRequest request, List<FieldErrorItem> errors) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setType(URI.create("https://campus.lostandfound.edu/errors/" + slug));
        pd.setTitle(title);
        pd.setInstance(URI.create(request.getRequestURI()));
        pd.setProperty("timestamp", Instant.now().toString());
        pd.setProperty("errors", errors);
        return pd;
    }
}
