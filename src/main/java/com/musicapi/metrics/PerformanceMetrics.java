package com.musicapi.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

/**
 * Custom metrics collector for application-level monitoring.
 * Tracks cache performance, API usage, and business metrics.
 */
@Component
public class PerformanceMetrics {

    private final Counter cacheHitCounter;
    private final Counter cacheMissCounter;
    private final Counter apiRequestCounter;
    private final Counter authFailureCounter;
    private final Counter rateLimitCounter;
    private final Counter uploadSizeCounter;
    private final Timer dbQueryTimer;

    public PerformanceMetrics(MeterRegistry meterRegistry) {
        this.cacheHitCounter = meterRegistry.counter("cache.hits", "type", "redis");
        this.cacheMissCounter = meterRegistry.counter("cache.misses", "type", "redis");
        this.apiRequestCounter = meterRegistry.counter("api.requests.total");
        this.authFailureCounter = meterRegistry.counter("auth.failures", "type", "invalid_credentials");
        this.rateLimitCounter = meterRegistry.counter("rate.limit.hits");
        this.uploadSizeCounter = meterRegistry.counter("file.uploads.bytes", "unit", "bytes");
        this.dbQueryTimer = Timer.builder("db.query.duration")
                .description("Database query execution time")
                .publishPercentiles(0.5, 0.95, 0.99)
                .register(meterRegistry);
    }

    /**
     * Record a cache hit event.
     */
    public void recordCacheHit() {
        cacheHitCounter.increment();
    }

    /**
     * Record a cache miss event.
     */
    public void recordCacheMiss() {
        cacheMissCounter.increment();
    }

    /**
     * Record an API request.
     */
    public void recordApiRequest() {
        apiRequestCounter.increment();
    }

    /**
     * Record an authentication failure.
     */
    public void recordAuthFailure() {
        authFailureCounter.increment();
    }

    /**
     * Record a rate limit violation.
     */
    public void recordRateLimitHit() {
        rateLimitCounter.increment();
    }

    /**
     * Record file upload size in bytes.
     *
     * @param bytes Number of bytes uploaded
     */
    public void recordUploadSize(long bytes) {
        uploadSizeCounter.increment(bytes);
    }

    /**
     * Record database query execution time.
     * Returns a Timer.Sample for starting/stopping the measurement.
     *
     * @return Timer sample for recording
     */
    public Timer.Sample startDatabaseTimer() {
        return Timer.start();
    }

    /**
     * Stop database timer and record the execution time.
     *
     * @param sample Timer sample started by startDatabaseTimer()
     */
    public void stopDatabaseTimer(Timer.Sample sample) {
        sample.stop(dbQueryTimer);
    }

    /**
     * Record database query execution time with tag.
     *
     * @param callable Function to execute and measure
     * @param <T> Return type of callable
     * @return Result of callable execution
     */
    public <T> T recordDatabaseQuery(java.util.concurrent.Callable<T>) throws Exception {
        Timer.Sample sample = Timer.start();
        try {
            return callable.call();
        } finally {
            sample.stop(dbQueryTimer);
        }
    }

    /**
     * Get current cache hit count.
     *
     * @return Number of cache hits
     */
    public double getCacheHitCount() {
        return cacheHitCounter.count();
    }

    /**
     * Get current cache miss count.
     *
     * @return Number of cache misses
     */
    public double getCacheMissCount() {
        return cacheMissCounter.count();
    }

    /**
     * Calculate cache hit ratio.
     *
     * @return Cache hit ratio (0.0 to 1.0)
     */
    public double getCacheHitRatio() {
        double hits = cacheHitCounter.count();
        double misses = cacheMissCounter.count();
        double total = hits + misses;
        return total > 0 ? hits / total : 0.0;
    }

    /**
     * Get current API request count.
     *
     * @return Total API requests
     */
    public double getApiRequestCount() {
        return apiRequestCounter.count();
    }

    /**
     * Get current authentication failure count.
     *
     * @return Total auth failures
     */
    public double getAuthFailureCount() {
        return authFailureCounter.count();
    }

    /**
     * Get current rate limit violation count.
     *
     * @return Total rate limit hits
     */
    public double getRateLimitCount() {
        return rateLimitCounter.count();
    }

    /**
     * Get total bytes uploaded.
     *
     * @return Total upload size in bytes
     */
    public double getTotalUploadSize() {
        return uploadSizeCounter.count();
    }
}
