package com.musicapi.exception;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Problem Detail Response following RFC 7807
 * Standardized error response format for HTTP APIs
 */
@Schema(name = "ProblemDetail", description = "Error response following RFC 7807")
public class ProblemDetail implements Serializable {

    @JsonProperty("type")
    @Schema(description = "A URI reference identifying the problem type", example = "https://api.example.com/docs/errors/validation-error")
    private String type;

    @JsonProperty("title")
    @Schema(description = "A short, human-readable summary of the problem type", example = "Validation Error")
    private String title;

    @JsonProperty("status")
    @Schema(description = "The HTTP status code", example = "400")
    private int status;

    @JsonProperty("detail")
    @Schema(description = "A human-readable explanation specific to this occurrence", example = "Missing required field: 'name'")
    private String detail;

    @JsonProperty("instance")
    @Schema(description = "A URI reference identifying the specific occurrence of the problem", example = "/api/v1/artists")
    private String instance;

    @JsonProperty("timestamp")
    @Schema(description = "The date/time when the problem occurred", example = "2026-01-31T10:30:00")
    private LocalDateTime timestamp;

    @JsonProperty("errors")
    @Schema(description = "Additional details about validation errors", example = "[{\"field\": \"name\", \"message\": \"Name is required\"}]")
    private List<FieldError> errors;

    @JsonProperty("trace_id")
    @Schema(description = "Unique identifier for tracking the error in logs", example = "abc123def456")
    private String traceId;

    // Constructors
    public ProblemDetail() {
        this.timestamp = LocalDateTime.now();
    }

    public ProblemDetail(String type, String title, int status, String detail, String instance) {
        this();
        this.type = type;
        this.title = title;
        this.status = status;
        this.detail = detail;
        this.instance = instance;
    }

    // Getters and Setters
    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getDetail() {
        return detail;
    }

    public void setDetail(String detail) {
        this.detail = detail;
    }

    public String getInstance() {
        return instance;
    }

    public void setInstance(String instance) {
        this.instance = instance;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public List<FieldError> getErrors() {
        return errors;
    }

    public void setErrors(List<FieldError> errors) {
        this.errors = errors;
    }

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    /**
     * Nested class for field-level validation errors
     */
    public static class FieldError implements Serializable {
        @JsonProperty("field")
        private String field;

        @JsonProperty("message")
        private String message;

        @JsonProperty("rejected_value")
        private Object rejectedValue;

        public FieldError() {}

        public FieldError(String field, String message) {
            this.field = field;
            this.message = message;
        }

        public FieldError(String field, String message, Object rejectedValue) {
            this.field = field;
            this.message = message;
            this.rejectedValue = rejectedValue;
        }

        // Getters and Setters
        public String getField() {
            return field;
        }

        public void setField(String field) {
            this.field = field;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public Object getRejectedValue() {
            return rejectedValue;
        }

        public void setRejectedValue(Object rejectedValue) {
            this.rejectedValue = rejectedValue;
        }
    }
}
