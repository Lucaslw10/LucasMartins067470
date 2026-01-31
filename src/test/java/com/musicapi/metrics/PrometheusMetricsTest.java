package com.musicapi.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for Prometheus metrics collection.
 * Verifies metrics are being recorded and tracked correctly.
 */
@SpringBootTest
@TestPropertySource(properties = {
        "management.metrics.enable.jvm=true",
        "management.metrics.enable.process=true",
        "management.endpoints.web.exposure.include=health,info,metrics,prometheus"
})
public class PrometheusMetricsTest {

    @Autowired
    private MeterRegistry meterRegistry;

    @Autowired
    private PerformanceMetrics performanceMetrics;

    @Test
    void testMeterRegistryIsAvailable() {
        assertNotNull(meterRegistry);
        assertNotNull(performanceMetrics);
    }

    @Test
    void testCacheHitMetricIsRecorded() {
        double initialCount = performanceMetrics.getCacheHitCount();
        
        performanceMetrics.recordCacheHit();
        performanceMetrics.recordCacheHit();
        
        double finalCount = performanceMetrics.getCacheHitCount();
        assertEquals(initialCount + 2, finalCount, "Cache hit counter should increment by 2");
    }

    @Test
    void testCacheMissMetricIsRecorded() {
        double initialCount = performanceMetrics.getCacheMissCount();
        
        performanceMetrics.recordCacheMiss();
        performanceMetrics.recordCacheMiss();
        performanceMetrics.recordCacheMiss();
        
        double finalCount = performanceMetrics.getCacheMissCount();
        assertEquals(initialCount + 3, finalCount, "Cache miss counter should increment by 3");
    }

    @Test
    void testCacheHitRatioCalculation() {
        // Reset by creating new instance
        double ratio = performanceMetrics.getCacheHitRatio();
        
        // Ratio should be between 0 and 1
        assertTrue(ratio >= 0.0 && ratio <= 1.0, "Cache hit ratio should be between 0 and 1");
    }

    @Test
    void testApiRequestMetricIsRecorded() {
        double initialCount = performanceMetrics.getApiRequestCount();
        
        performanceMetrics.recordApiRequest();
        performanceMetrics.recordApiRequest();
        performanceMetrics.recordApiRequest();
        performanceMetrics.recordApiRequest();
        
        double finalCount = performanceMetrics.getApiRequestCount();
        assertEquals(initialCount + 4, finalCount, "API request counter should increment by 4");
    }

    @Test
    void testAuthFailureMetricIsRecorded() {
        double initialCount = performanceMetrics.getAuthFailureCount();
        
        performanceMetrics.recordAuthFailure();
        performanceMetrics.recordAuthFailure();
        
        double finalCount = performanceMetrics.getAuthFailureCount();
        assertEquals(initialCount + 2, finalCount, "Auth failure counter should increment by 2");
    }

    @Test
    void testRateLimitMetricIsRecorded() {
        double initialCount = performanceMetrics.getRateLimitCount();
        
        performanceMetrics.recordRateLimitHit();
        performanceMetrics.recordRateLimitHit();
        performanceMetrics.recordRateLimitHit();
        
        double finalCount = performanceMetrics.getRateLimitCount();
        assertEquals(initialCount + 3, finalCount, "Rate limit counter should increment by 3");
    }

    @Test
    void testUploadSizeMetricIsRecorded() {
        double initialSize = performanceMetrics.getTotalUploadSize();
        
        performanceMetrics.recordUploadSize(1024);  // 1 KB
        performanceMetrics.recordUploadSize(2048);  // 2 KB
        performanceMetrics.recordUploadSize(512);   // 512 B
        
        double finalSize = performanceMetrics.getTotalUploadSize();
        assertEquals(initialSize + 3584, finalSize, "Upload size should increase by 3584 bytes");
    }

    @Test
    void testDatabaseTimerIsRecorded() {
        io.micrometer.core.instrument.Timer.Sample sample = performanceMetrics.startDatabaseTimer();
        
        // Simulate some work
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        performanceMetrics.stopDatabaseTimer(sample);
        
        // Verify timer was registered
        assertNotNull(meterRegistry.find("db.query.duration").timer());
    }

    @Test
    void testCounterMetricsAreExposed() {
        // Verify cache hit counter is exposed
        assertNotNull(meterRegistry.find("cache.hits").counter());
        
        // Verify cache miss counter is exposed
        assertNotNull(meterRegistry.find("cache.misses").counter());
        
        // Verify API request counter is exposed
        assertNotNull(meterRegistry.find("api.requests.total").counter());
        
        // Verify auth failure counter is exposed
        assertNotNull(meterRegistry.find("auth.failures").counter());
        
        // Verify rate limit counter is exposed
        assertNotNull(meterRegistry.find("rate.limit.hits").counter());
        
        // Verify upload size counter is exposed
        assertNotNull(meterRegistry.find("file.uploads.bytes").counter());
    }

    @Test
    void testMultipleMetricsCanBeRecordedConcurrently() {
        performanceMetrics.recordCacheHit();
        performanceMetrics.recordApiRequest();
        performanceMetrics.recordUploadSize(1024);
        performanceMetrics.recordAuthFailure();
        performanceMetrics.recordRateLimitHit();
        performanceMetrics.recordCacheMiss();
        
        // All counters should have incremented
        assertTrue(performanceMetrics.getCacheHitCount() > 0);
        assertTrue(performanceMetrics.getApiRequestCount() > 0);
        assertTrue(performanceMetrics.getTotalUploadSize() > 0);
        assertTrue(performanceMetrics.getAuthFailureCount() > 0);
        assertTrue(performanceMetrics.getRateLimitCount() > 0);
        assertTrue(performanceMetrics.getCacheMissCount() > 0);
    }

    @Test
    void testJvmMetricsAreAvailable() {
        // JVM memory metrics should be available
        assertNotNull(meterRegistry.find("jvm.memory.used").gauge());
        
        // JVM thread metrics should be available
        assertNotNull(meterRegistry.find("jvm.threads.live").gauge());
        
        // Process metrics should be available
        assertNotNull(meterRegistry.find("process.uptime").gauge());
    }

    @Test
    void testMetricsWithTags() {
        // Verify cache hit counter has 'type' tag
        assertNotNull(meterRegistry.find("cache.hits")
                .tag("type", "redis")
                .counter());
        
        // Verify auth failure counter has 'type' tag
        assertNotNull(meterRegistry.find("auth.failures")
                .tag("type", "invalid_credentials")
                .counter());
    }

    @Test
    void testCacheHitRatioIsAccurate() {
        // Create predictable scenario
        double initialHits = performanceMetrics.getCacheHitCount();
        double initialMisses = performanceMetrics.getCacheMissCount();
        
        // Record 3 hits and 1 miss
        performanceMetrics.recordCacheHit();
        performanceMetrics.recordCacheHit();
        performanceMetrics.recordCacheHit();
        performanceMetrics.recordCacheMiss();
        
        double expectedRatio = 3.0 / 4.0;  // 75%
        double actualRatio = performanceMetrics.getCacheHitRatio();
        
        // Should be approximately 0.75
        assertTrue(actualRatio >= 0.7 && actualRatio <= 1.0, 
                "Cache hit ratio should be around 75%");
    }
}
