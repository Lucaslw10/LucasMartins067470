package com.musicapi.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.NoHandlerFoundException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {

    @InjectMocks
    private GlobalExceptionHandler globalExceptionHandler;

    private WebRequest webRequest;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        webRequest = mock(WebRequest.class);
        when(webRequest.getDescription(false)).thenReturn("uri=/api/v1/test");
        mockMvc = MockMvcBuilders.standaloneSetup(globalExceptionHandler).build();
    }

    @Test
    void testHandleInvalidFileException() {
        InvalidFileException ex = new InvalidFileException("File type not allowed");

        ResponseEntity<ProblemDetail> response = globalExceptionHandler.handleInvalidFileException(ex, webRequest);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Invalid File", response.getBody().getTitle());
        assertTrue(response.getBody().getDetail().contains("File type not allowed"));
        assertNotNull(response.getBody().getTraceId());
    }

    @Test
    void testHandleBadCredentialsException() {
        BadCredentialsException ex = new BadCredentialsException("Invalid credentials");

        ResponseEntity<ProblemDetail> response = globalExceptionHandler.handleBadCredentialsException(ex, webRequest);

        assertNotNull(response);
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Authentication Failed", response.getBody().getTitle());
        assertEquals(401, response.getBody().getStatus());
        assertNotNull(response.getBody().getTraceId());
    }

    @Test
    void testHandleNoHandlerFoundException() throws NoHandlerFoundException {
        NoHandlerFoundException ex = new NoHandlerFoundException("GET", "/not-found", null);

        ResponseEntity<ProblemDetail> response = globalExceptionHandler.handleNoHandlerFoundException(ex, webRequest);

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Resource Not Found", response.getBody().getTitle());
        assertEquals(404, response.getBody().getStatus());
        assertNotNull(response.getBody().getTraceId());
    }

    @Test
    void testHandleRuntimeExceptionNotFound() {
        RuntimeException ex = new RuntimeException("Album not found");

        ResponseEntity<ProblemDetail> response = globalExceptionHandler.handleRuntimeException(ex, webRequest);

        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Resource Not Found", response.getBody().getTitle());
        assertEquals(404, response.getBody().getStatus());
        assertNotNull(response.getBody().getTraceId());
    }

    @Test
    void testHandleRuntimeExceptionConflict() {
        RuntimeException ex = new RuntimeException("Username already exists");

        ResponseEntity<ProblemDetail> response = globalExceptionHandler.handleRuntimeException(ex, webRequest);

        assertNotNull(response);
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Conflict", response.getBody().getTitle());
        assertEquals(409, response.getBody().getStatus());
        assertNotNull(response.getBody().getTraceId());
    }

    @Test
    void testHandleRuntimeExceptionUnauthorized() {
        RuntimeException ex = new RuntimeException("unauthorized access");

        ResponseEntity<ProblemDetail> response = globalExceptionHandler.handleRuntimeException(ex, webRequest);

        assertNotNull(response);
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Unauthorized", response.getBody().getTitle());
        assertEquals(401, response.getBody().getStatus());
        assertNotNull(response.getBody().getTraceId());
    }

    @Test
    void testHandleRuntimeExceptionGeneric() {
        RuntimeException ex = new RuntimeException("Some unexpected error");

        ResponseEntity<ProblemDetail> response = globalExceptionHandler.handleRuntimeException(ex, webRequest);

        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Internal Server Error", response.getBody().getTitle());
        assertEquals(500, response.getBody().getStatus());
        assertNotNull(response.getBody().getTraceId());
    }

    @Test
    void testHandleGlobalException() {
        Exception ex = new Exception("Unexpected error");

        ResponseEntity<ProblemDetail> response = globalExceptionHandler.handleGlobalException(ex, webRequest);

        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Internal Server Error", response.getBody().getTitle());
        assertEquals(500, response.getBody().getStatus());
        assertTrue(response.getBody().getDetail().contains("trace ID"));
        assertNotNull(response.getBody().getTraceId());
    }

    @Test
    void testProblemDetailStructure() {
        ProblemDetail detail = new ProblemDetail(
                "https://api.example.com/errors/test",
                "Test Error",
                400,
                "Test detail",
                "/api/test"
        );

        assertEquals("https://api.example.com/errors/test", detail.getType());
        assertEquals("Test Error", detail.getTitle());
        assertEquals(400, detail.getStatus());
        assertEquals("Test detail", detail.getDetail());
        assertEquals("/api/test", detail.getInstance());
        assertNotNull(detail.getTimestamp());
    }

    @Test
    void testProblemDetailFieldError() {
        ProblemDetail.FieldError fieldError = new ProblemDetail.FieldError(
                "name",
                "Name is required",
                "empty"
        );

        assertEquals("name", fieldError.getField());
        assertEquals("Name is required", fieldError.getMessage());
        assertEquals("empty", fieldError.getRejectedValue());
    }

    @Test
    void testHandleMethodArgumentNotValidException() {
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.getAllErrors()).thenReturn(java.util.Collections.emptyList());

        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, bindingResult);

        ResponseEntity<ProblemDetail> response = globalExceptionHandler.handleValidationException(ex, webRequest);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Validation Failed", response.getBody().getTitle());
        assertEquals(400, response.getBody().getStatus());
        assertNotNull(response.getBody().getTraceId());
    }

    @Test
    void testTraceIdGeneration() {
        RuntimeException ex = new RuntimeException("Test error");

        ResponseEntity<ProblemDetail> response1 = globalExceptionHandler.handleRuntimeException(ex, webRequest);
        ResponseEntity<ProblemDetail> response2 = globalExceptionHandler.handleRuntimeException(ex, webRequest);

        assertNotNull(response1.getBody().getTraceId());
        assertNotNull(response2.getBody().getTraceId());
        // Trace IDs should be different
        assertNotEquals(response1.getBody().getTraceId(), response2.getBody().getTraceId());
    }
}
