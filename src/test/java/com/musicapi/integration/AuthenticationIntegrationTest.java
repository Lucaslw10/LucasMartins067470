package com.musicapi.integration;

import com.musicapi.dto.AuthResponse;
import com.musicapi.dto.LoginRequest;
import com.musicapi.dto.RegisterRequest;
import com.musicapi.entity.User;
import com.musicapi.repository.UserRepository;
import com.musicapi.service.AuthService;
import com.musicapi.security.JwtTokenUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration Tests for Authentication Service with Real PostgreSQL
 * Tests JWT token generation, validation, and refresh mechanisms
 */
@SpringBootTest
@Testcontainers
@ActiveProfiles("test")
class AuthenticationIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("musicdb_test")
            .withUsername("testuser")
            .withPassword("testpass");

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @BeforeEach
    void setUp() {
        // Clear user repository before each test
        userRepository.deleteAll();
    }

    @Test
    void testRegisterNewUser() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("testuser");
        request.setPassword("password123");
        request.setEmail("test@example.com");

        AuthResponse response = authService.register(request);

        assertNotNull(response);
        assertNotNull(response.getAccessToken());
        assertNotNull(response.getRefreshToken());
        assertEquals("Bearer", response.getTokenType());
        assertEquals(300000, response.getExpiresIn());

        // Verify user was created in database
        User user = userRepository.findByUsername("testuser").orElseThrow();
        assertEquals("testuser", user.getUsername());
        assertEquals("test@example.com", user.getEmail());
        assertEquals(User.Role.USER, user.getRole());
    }

    @Test
    void testRegisterDuplicateUsername() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("duplicate");
        request.setPassword("password123");
        request.setEmail("test@example.com");

        authService.register(request);

        // Try to register same username again
        RegisterRequest duplicate = new RegisterRequest();
        duplicate.setUsername("duplicate");
        duplicate.setPassword("different");
        duplicate.setEmail("different@example.com");

        assertThrows(RuntimeException.class, () -> authService.register(duplicate));
    }

    @Test
    void testRegisterDuplicateEmail() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("user1");
        request.setPassword("password123");
        request.setEmail("duplicate@example.com");

        authService.register(request);

        // Try to register same email
        RegisterRequest duplicate = new RegisterRequest();
        duplicate.setUsername("user2");
        duplicate.setPassword("password123");
        duplicate.setEmail("duplicate@example.com");

        assertThrows(RuntimeException.class, () -> authService.register(duplicate));
    }

    @Test
    void testLoginAfterRegistration() {
        // Register user
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setUsername("testuser");
        registerRequest.setPassword("password123");
        registerRequest.setEmail("test@example.com");
        authService.register(registerRequest);

        // Login
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");

        AuthResponse response = authService.login(loginRequest);

        assertNotNull(response);
        assertNotNull(response.getAccessToken());
        assertNotNull(response.getRefreshToken());
    }

    @Test
    void testLoginWithInvalidCredentials() {
        // Register user
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setUsername("testuser");
        registerRequest.setPassword("password123");
        registerRequest.setEmail("test@example.com");
        authService.register(registerRequest);

        // Try to login with wrong password
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("wrongpassword");

        assertThrows(Exception.class, () -> authService.login(loginRequest));
    }

    @Test
    void testAccessTokenContainsUsername() {
        // Register and login
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setUsername("tokentestuser");
        registerRequest.setPassword("password123");
        registerRequest.setEmail("token@example.com");
        AuthResponse response = authService.register(registerRequest);

        // Extract username from token
        String token = response.getAccessToken();
        String username = jwtTokenUtil.getUsernameFromToken(token);

        assertEquals("tokentestuser", username);
    }

    @Test
    void testRefreshTokenGeneration() {
        // Register
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setUsername("refreshuser");
        registerRequest.setPassword("password123");
        registerRequest.setEmail("refresh@example.com");
        AuthResponse response = authService.register(registerRequest);

        String refreshToken = response.getRefreshToken();
        assertNotNull(refreshToken);
        assertNotEquals(response.getAccessToken(), refreshToken);
    }

    @Test
    void testRefreshTokenCanBeUsedForNewAccessToken() {
        // Register
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setUsername("refreshtestuser");
        registerRequest.setPassword("password123");
        registerRequest.setEmail("refreshtest@example.com");
        AuthResponse response = authService.register(registerRequest);

        String originalAccessToken = response.getAccessToken();
        String refreshToken = response.getRefreshToken();

        // Use refresh token to get new access token
        AuthResponse newResponse = authService.refreshToken(refreshToken);

        assertNotNull(newResponse.getAccessToken());
        assertNotNull(newResponse.getRefreshToken());
        // New access token should be different from old one
        assertNotEquals(originalAccessToken, newResponse.getAccessToken());
    }

    @Test
    void testMultipleRefreshes() {
        // Register
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setUsername("multirefreshuser");
        registerRequest.setPassword("password123");
        registerRequest.setEmail("multirefresh@example.com");
        AuthResponse response = authService.register(registerRequest);

        String firstRefreshToken = response.getRefreshToken();

        // First refresh
        AuthResponse refreshed1 = authService.refreshToken(firstRefreshToken);
        String secondRefreshToken = refreshed1.getRefreshToken();

        // Second refresh
        AuthResponse refreshed2 = authService.refreshToken(secondRefreshToken);
        String thirdAccessToken = refreshed2.getAccessToken();

        assertNotNull(thirdAccessToken);
        assertEquals("multirefreshuser", jwtTokenUtil.getUsernameFromToken(thirdAccessToken));
    }

    @Test
    void testPasswordsAreEncrypted() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("encryptuser");
        request.setPassword("plainpassword123");
        request.setEmail("encrypt@example.com");

        authService.register(request);

        User user = userRepository.findByUsername("encryptuser").orElseThrow();
        
        // Password should be encrypted, not plain text
        assertNotEquals("plainpassword123", user.getPassword());
        // But it should still allow login
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("encryptuser");
        loginRequest.setPassword("plainpassword123");
        
        assertDoesNotThrow(() -> authService.login(loginRequest));
    }

    @Test
    void testUserRoleIsSetCorrectly() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("roleuser");
        request.setPassword("password123");
        request.setEmail("role@example.com");

        authService.register(request);

        User user = userRepository.findByUsername("roleuser").orElseThrow();
        assertEquals(User.Role.USER, user.getRole());
    }

    @Test
    void testTokenExpirationTime() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("expirationuser");
        request.setPassword("password123");
        request.setEmail("expiration@example.com");

        AuthResponse response = authService.register(request);

        // Check expiration is 5 minutes (300000 ms)
        assertEquals(300000, response.getExpiresIn());
    }
}
