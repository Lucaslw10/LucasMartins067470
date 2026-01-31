package com.musicapi.config;

import io.minio.MinioClient;
import io.minio.BucketExistsArgs;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.health.AbstractHealthIndicator;
import org.springframework.boot.actuate.health.Health;
import org.springframework.stereotype.Component;

/**
 * Custom Health Indicator for MinIO Server
 * Verifies MinIO connectivity and bucket availability
 */
@Component("minioHealth")
public class MinioHealthIndicator extends AbstractHealthIndicator {

    @Autowired
    private MinioClient minioClient;

    @Value("${minio.endpoint}")
    private String endpoint;

    @Value("${minio.bucket-name}")
    private String bucketName;

    @Override
    protected void doHealthCheck(Health.Builder builder) {
        try {
            // Check if bucket exists and is accessible
            boolean bucketExists = minioClient.bucketExists(
                    BucketExistsArgs.builder()
                            .bucket(bucketName)
                            .build()
            );

            if (bucketExists) {
                builder.up()
                        .withDetail("status", "MinIO is healthy")
                        .withDetail("endpoint", endpoint)
                        .withDetail("bucket", bucketName)
                        .withDetail("bucketAccessible", true);
            } else {
                builder.down()
                        .withDetail("status", "MinIO bucket does not exist")
                        .withDetail("endpoint", endpoint)
                        .withDetail("bucket", bucketName)
                        .withDetail("bucketAccessible", false);
            }
        } catch (Exception e) {
            builder.down()
                    .withDetail("status", "MinIO is unavailable")
                    .withDetail("endpoint", endpoint)
                    .withDetail("bucket", bucketName)
                    .withDetail("error", e.getMessage())
                    .withDetail("errorType", e.getClass().getSimpleName());
        }
    }
}
