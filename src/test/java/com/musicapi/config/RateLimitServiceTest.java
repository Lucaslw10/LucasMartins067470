package com.musicapi.config;

import io.github.bucket4j.Bucket;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class RateLimitServiceTest {

    @InjectMocks
    private RateLimitService rateLimitService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(rateLimitService, "capacity", 10L);
        ReflectionTestUtils.setField(rateLimitService, "refillTokens", 10L);
        ReflectionTestUtils.setField(rateLimitService, "refillDurationMinutes", 1L);
    }

    @Test
    void testResolveBucketCreatesNewBucket() {
        Bucket bucket = rateLimitService.resolveBucket("testuser");
        
        assertNotNull(bucket);
        assertNotNull(bucket.tryConsumeAndReturnRemaining(1));
    }

    @Test
    void testResolveBucketReturnsSameBucketForSameUser() {
        Bucket bucket1 = rateLimitService.resolveBucket("testuser");
        Bucket bucket2 = rateLimitService.resolveBucket("testuser");
        
        assertSame(bucket1, bucket2);
    }

    @Test
    void testResolveBucketReturnsDifferentBucketsForDifferentUsers() {
        Bucket bucket1 = rateLimitService.resolveBucket("user1");
        Bucket bucket2 = rateLimitService.resolveBucket("user2");
        
        assertNotSame(bucket1, bucket2);
    }

    @Test
    void testBucketAllowsTokenConsumption() {
        Bucket bucket = rateLimitService.resolveBucket("testuser");
        
        // Should allow consumption of tokens
        for (int i = 0; i < 10; i++) {
            var probe = bucket.tryConsumeAndReturnRemaining(1);
            assertTrue(probe.isConsumed(), "Should allow token " + (i + 1));
        }
    }

    @Test
    void testBucketRejectsWhenCapacityExceeded() {
        Bucket bucket = rateLimitService.resolveBucket("testuser");
        
        // Consume all 10 tokens
        for (int i = 0; i < 10; i++) {
            bucket.tryConsumeAndReturnRemaining(1);
        }
        
        // 11th request should be rejected
        var probe = bucket.tryConsumeAndReturnRemaining(1);
        assertFalse(probe.isConsumed(), "Should reject when capacity exceeded");
    }

    @Test
    void testBucketRemainingTokensDecreases() {
        Bucket bucket = rateLimitService.resolveBucket("testuser");
        
        var probe1 = bucket.tryConsumeAndReturnRemaining(1);
        assertTrue(probe1.isConsumed());
        assertEquals(9, probe1.getRemainingTokens());
        
        var probe2 = bucket.tryConsumeAndReturnRemaining(1);
        assertTrue(probe2.isConsumed());
        assertEquals(8, probe2.getRemainingTokens());
    }

    @Test
    void testMultipleUsersHaveSeparateRateLimits() {
        Bucket bucket1 = rateLimitService.resolveBucket("user1");
        Bucket bucket2 = rateLimitService.resolveBucket("user2");
        
        // Consume tokens for user1
        for (int i = 0; i < 10; i++) {
            bucket1.tryConsumeAndReturnRemaining(1);
        }
        
        // User2 should still have tokens
        var probe = bucket2.tryConsumeAndReturnRemaining(1);
        assertTrue(probe.isConsumed());
        assertEquals(9, probe.getRemainingTokens());
    }

    @Test
    void testWaitTimeForRefillIsCalculated() {
        Bucket bucket = rateLimitService.resolveBucket("testuser");
        
        // Consume all tokens
        for (int i = 0; i < 10; i++) {
            bucket.tryConsumeAndReturnRemaining(1);
        }
        
        // Next request should provide wait time
        var probe = bucket.tryConsumeAndReturnRemaining(1);
        assertFalse(probe.isConsumed());
        assertTrue(probe.getNanosToWaitForRefill() > 0);
    }
}
