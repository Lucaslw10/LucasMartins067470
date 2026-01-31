package com.musicapi.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Global Exception Handler for REST API
 * Implements RFC 7807 - Problem Details for HTTP APIs
 * 
 * Handles all exceptions thrown by controllers and services
 * Returns standardized error responses with detailed information
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final String ERROR_TYPE_PREFIX = "https://api.example.com/docs/errors/";

    /**
     * Handle validation errors from @Valid annotation
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidationException(
            MethodArgumentNotValidException ex, WebRequest request) {
        
        String traceId = generateTraceId();
        MDC.put("traceId", traceId);

        List<ProblemDetail.FieldError> fieldErrors = new ArrayList<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String message = error.getDefaultMessage();
            Object rejectedValue = ((FieldError) error).getRejectedValue();
            fieldErrors.add(new ProblemDetail.FieldError(fieldName, message, rejectedValue));
        });

        ProblemDetail problemDetail = new ProblemDetail(
                ERROR_TYPE_PREFIX + "validation-error",
                "Validation Failed",
                HttpStatus.BAD_REQUEST.value(),
                "Input validation failed. Check 'errors' field for details.",
                request.getDescription(false).replace("uri=", "")
        );
        problemDetail.setErrors(fieldErrors);
        problemDetail.setTraceId(traceId);

        logger.warn("Validation error - Trace ID: {}", traceId, ex);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problemDetail);
    }

    /**
     * Handle invalid file upload exceptions
     */
    @ExceptionHandler(InvalidFileException.class)
    public ResponseEntity<ProblemDetail> handleInvalidFileException(
            InvalidFileException ex, WebRequest request) {
        
        String traceId = generateTraceId();
        MDC.put("traceId", traceId);

        ProblemDetail problemDetail = new ProblemDetail(
                ERROR_TYPE_PREFIX + "invalid-file",
                "Invalid File",
                HttpStatus.BAD_REQUEST.value(),
                ex.getMessage(),
                request.getDescription(false).replace("uri=", "")
        );
        problemDetail.setTraceId(traceId);

        logger.warn("Invalid file upload - Trace ID: {}", traceId, ex);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problemDetail);
    }

    /**
     * Handle authentication errors
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ProblemDetail> handleBadCredentialsException(
            BadCredentialsException ex, WebRequest request) {
        
        String traceId = generateTraceId();
        MDC.put("traceId", traceId);

        ProblemDetail problemDetail = new ProblemDetail(
                ERROR_TYPE_PREFIX + "authentication-error",
                "Authentication Failed",
                HttpStatus.UNAUTHORIZED.value(),
                "Invalid username or password",
                request.getDescription(false).replace("uri=", "")
        );
        problemDetail.setTraceId(traceId);

        logger.warn("Authentication error - Trace ID: {}", traceId);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(problemDetail);
    }

    /**
     * Handle resource not found exceptions
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ProblemDetail> handleNoHandlerFoundException(
            NoHandlerFoundException ex, WebRequest request) {
        
        String traceId = generateTraceId();
        MDC.put("traceId", traceId);

        ProblemDetail problemDetail = new ProblemDetail(
                ERROR_TYPE_PREFIX + "not-found",
                "Resource Not Found",
                HttpStatus.NOT_FOUND.value(),
                "The requested resource was not found: " + ex.getRequestURL(),
                request.getDescription(false).replace("uri=", "")
        );
        problemDetail.setTraceId(traceId);

        logger.info("Resource not found - Trace ID: {}", traceId);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problemDetail);
    }

    /**
     * Handle runtime exceptions (generic errors in business logic)
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ProblemDetail> handleRuntimeException(
            RuntimeException ex, WebRequest request) {
        
        String traceId = generateTraceId();
        MDC.put("traceId", traceId);

        // Determine status based on exception message or type
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        String title = "Internal Server Error";
        String type = ERROR_TYPE_PREFIX + "internal-server-error";

        if (ex.getMessage() != null) {
            if (ex.getMessage().contains("not found")) {
                status = HttpStatus.NOT_FOUND;
                title = "Resource Not Found";
                type = ERROR_TYPE_PREFIX + "not-found";
            } else if (ex.getMessage().contains("already exists")) {
                status = HttpStatus.CONFLICT;
                title = "Conflict";
                type = ERROR_TYPE_PREFIX + "conflict";
            } else if (ex.getMessage().contains("unauthorized")) {
                status = HttpStatus.UNAUTHORIZED;
                title = "Unauthorized";
                type = ERROR_TYPE_PREFIX + "unauthorized";
            } else if (ex.getMessage().contains("forbidden")) {
                status = HttpStatus.FORBIDDEN;
                title = "Forbidden";
                type = ERROR_TYPE_PREFIX + "forbidden";
            }
        }

        ProblemDetail problemDetail = new ProblemDetail(
                type,
                title,
                status.value(),
                ex.getMessage() != null ? ex.getMessage() : "An unexpected error occurred",
                request.getDescription(false).replace("uri=", "")
        );
        problemDetail.setTraceId(traceId);

        logger.error("Runtime exception - Trace ID: {}", traceId, ex);
        return ResponseEntity.status(status).body(problemDetail);
    }

    /**
     * Handle all other exceptions
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleGlobalException(
            Exception ex, WebRequest request) {
        
        String traceId = generateTraceId();
        MDC.put("traceId", traceId);

        ProblemDetail problemDetail = new ProblemDetail(
                ERROR_TYPE_PREFIX + "internal-server-error",
                "Internal Server Error",
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "An unexpected error occurred. Please contact support with trace ID: " + traceId,
                request.getDescription(false).replace("uri=", "")
        );
        problemDetail.setTraceId(traceId);

        logger.error("Unhandled exception - Trace ID: {}", traceId, ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(problemDetail);
    }

    /**
     * Generate unique trace ID for error tracking
     */
    private String generateTraceId() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
