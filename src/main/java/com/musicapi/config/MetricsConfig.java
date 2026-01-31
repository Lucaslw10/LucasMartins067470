package com.musicapi.config;

import io.micrometer.core.aop.TimedAspect;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * Configuration for Prometheus metrics and monitoring.
 * Enables @Timed and @Counted annotations for method-level metrics.
 * Exposes metrics via /actuator/prometheus endpoint.
 */
@Configuration
@EnableAspectJAutoProxy
public class MetricsConfig {

    /**
     * Register timed aspect for @Timed annotation support.
     * Enables automatic method execution time recording.
     *
     * @param meterRegistry Micrometer registry
     * @return TimedAspect for AOP interception
     */
    @Bean
    public TimedAspect timedAspect(MeterRegistry meterRegistry) {
        return new TimedAspect(meterRegistry);
    }

    /**
     * Register custom cache hit/miss metrics.
     * Tracks cache efficiency across the application.
     *
     * @param meterRegistry Micrometer registry
     * @return Cache hit counter
     */
    @Bean
    public Counter cacheHitCounter(MeterRegistry meterRegistry) {
        return Counter.builder("cache.hits")
                .description("Total number of cache hits")
                .tag("type", "redis")
                .register(meterRegistry);
    }

    /**
     * Register cache miss counter for tracking cache misses.
     *
     * @param meterRegistry Micrometer registry
     * @return Cache miss counter
     */
    @Bean
    public Counter cacheMissCounter(MeterRegistry meterRegistry) {
        return Counter.builder("cache.misses")
                .description("Total number of cache misses")
                .tag("type", "redis")
                .register(meterRegistry);
    }

    /**
     * Register database query timer for performance monitoring.
     * Tracks execution time of database operations.
     *
     * @param meterRegistry Micrometer registry
     * @return Database query timer
     */
    @Bean
    public Timer dbQueryTimer(MeterRegistry meterRegistry) {
        return Timer.builder("db.query.duration")
                .description("Database query execution time")
                .publishPercentiles(0.5, 0.95, 0.99)
                .register(meterRegistry);
    }

    /**
     * Register API request counter for tracking API usage.
     *
     * @param meterRegistry Micrometer registry
     * @return API request counter
     */
    @Bean
    public Counter apiRequestCounter(MeterRegistry meterRegistry) {
        return Counter.builder("api.requests.total")
                .description("Total number of API requests")
                .register(meterRegistry);
    }

    /**
     * Register file upload size gauge for monitoring file uploads.
     *
     * @param meterRegistry Micrometer registry
     * @return Upload size counter
     */
    @Bean
    public Counter uploadSizeCounter(MeterRegistry meterRegistry) {
        return Counter.builder("file.uploads.bytes")
                .description("Total bytes uploaded")
                .baseUnit("bytes")
                .register(meterRegistry);
    }

    /**
     * Register authentication failure counter.
     *
     * @param meterRegistry Micrometer registry
     * @return Auth failure counter
     */
    @Bean
    public Counter authFailureCounter(MeterRegistry meterRegistry) {
        return Counter.builder("auth.failures")
                .description("Total authentication failures")
                .tag("type", "invalid_credentials")
                .register(meterRegistry);
    }

    /**
     * Register rate limit hit counter for tracking rate limit violations.
     *
     * @param meterRegistry Micrometer registry
     * @return Rate limit counter
     */
    @Bean
    public Counter rateLimitCounter(MeterRegistry meterRegistry) {
        return Counter.builder("rate.limit.hits")
                .description("Total rate limit violations")
                .register(meterRegistry);
    }
}
