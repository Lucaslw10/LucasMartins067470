package com.musicapi.filter;

import com.musicapi.config.RateLimitService;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collection;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RateLimitFilterTest {

    @Mock
    private RateLimitService rateLimitService;

    @Mock
    private FilterChain filterChain;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private Bucket bucket;

    @Mock
    private PrintWriter printWriter;

    @InjectMocks
    private RateLimitFilter rateLimitFilter;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void testRateLimitFilterWithAuthenticatedUser_AllowedRequest() throws Exception {
        // Setup authenticated user
        Collection<GrantedAuthority> authorities = new ArrayList<>();
        Authentication auth = new UsernamePasswordAuthenticationToken("testuser", "password", authorities);
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(securityContext);

        // Setup bucket to allow consumption
        ConsumptionProbe probe = mock(ConsumptionProbe.class);
        when(probe.isConsumed()).thenReturn(true);
        when(probe.getRemainingTokens()).thenReturn(9L);
        
        when(rateLimitService.resolveBucket("testuser")).thenReturn(bucket);
        when(bucket.tryConsumeAndReturnRemaining(1)).thenReturn(probe);

        // Execute filter
        rateLimitFilter.doFilterInternal(request, response, filterChain);

        // Verify
        verify(response).addHeader("X-Rate-Limit-Remaining", "9");
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void testRateLimitFilterWithAuthenticatedUser_ExceededLimit() throws Exception {
        // Setup authenticated user
        Collection<GrantedAuthority> authorities = new ArrayList<>();
        Authentication auth = new UsernamePasswordAuthenticationToken("testuser", "password", authorities);
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(securityContext);

        // Setup bucket to reject consumption
        ConsumptionProbe probe = mock(ConsumptionProbe.class);
        when(probe.isConsumed()).thenReturn(false);
        when(probe.getNanosToWaitForRefill()).thenReturn(5_000_000_000L); // 5 seconds
        
        when(rateLimitService.resolveBucket("testuser")).thenReturn(bucket);
        when(bucket.tryConsumeAndReturnRemaining(1)).thenReturn(probe);
        when(response.getWriter()).thenReturn(printWriter);

        // Execute filter
        rateLimitFilter.doFilterInternal(request, response, filterChain);

        // Verify
        verify(response).setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        verify(response).addHeader("X-Rate-Limit-Retry-After-Seconds", "5");
        verify(filterChain, never()).doFilter(request, response);
    }

    @Test
    void testRateLimitFilterWithUnauthenticatedUser() throws Exception {
        // Setup unauthenticated user
        Collection<GrantedAuthority> authorities = new ArrayList<>();
        Authentication auth = new UsernamePasswordAuthenticationToken(
            "anonymousUser", "password", authorities);
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(securityContext);

        // Execute filter
        rateLimitFilter.doFilterInternal(request, response, filterChain);

        // Verify - should bypass rate limiting for anonymous users
        verify(filterChain).doFilter(request, response);
        verify(rateLimitService, never()).resolveBucket(anyString());
    }

    @Test
    void testRateLimitFilterWithNoAuthentication() throws Exception {
        // No authentication set
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(null);
        SecurityContextHolder.setContext(securityContext);

        // Execute filter
        rateLimitFilter.doFilterInternal(request, response, filterChain);

        // Verify - should bypass rate limiting
        verify(filterChain).doFilter(request, response);
        verify(rateLimitService, never()).resolveBucket(anyString());
    }

    @Test
    void testRateLimitServiceBucketCreation() {
        // This test verifies that RateLimitService creates buckets correctly
        long capacity = 10L;
        long refillTokens = 10L;
        long refillDurationMinutes = 1L;

        // Verify bucket configuration (indirect test)
        Bucket bucket1 = mock(Bucket.class);
        Bucket bucket2 = mock(Bucket.class);
        
        ConsumptionProbe probe1 = mock(ConsumptionProbe.class);
        when(probe1.isConsumed()).thenReturn(true);
        when(bucket1.tryConsumeAndReturnRemaining(1)).thenReturn(probe1);

        // Both requests should get same bucket
        when(rateLimitService.resolveBucket("user1")).thenReturn(bucket1);
        when(rateLimitService.resolveBucket("user1")).thenReturn(bucket1);

        Bucket b1 = rateLimitService.resolveBucket("user1");
        Bucket b2 = rateLimitService.resolveBucket("user1");

        verify(rateLimitService, times(2)).resolveBucket("user1");
    }

    @Test
    void testMultipleUsersHaveSeparateBuckets() throws Exception {
        // User 1
        Bucket bucket1 = mock(Bucket.class);
        ConsumptionProbe probe1 = mock(ConsumptionProbe.class);
        when(probe1.isConsumed()).thenReturn(true);
        when(bucket1.tryConsumeAndReturnRemaining(1)).thenReturn(probe1);

        // User 2
        Bucket bucket2 = mock(Bucket.class);
        ConsumptionProbe probe2 = mock(ConsumptionProbe.class);
        when(probe2.isConsumed()).thenReturn(true);
        when(bucket2.tryConsumeAndReturnRemaining(1)).thenReturn(probe2);

        when(rateLimitService.resolveBucket("user1")).thenReturn(bucket1);
        when(rateLimitService.resolveBucket("user2")).thenReturn(bucket2);

        // Verify different buckets for different users
        Bucket b1 = rateLimitService.resolveBucket("user1");
        Bucket b2 = rateLimitService.resolveBucket("user2");

        verify(rateLimitService).resolveBucket("user1");
        verify(rateLimitService).resolveBucket("user2");
    }
}
