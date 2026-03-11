package com.hospital.ehrbase.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.BucketConfiguration;
import io.github.bucket4j.Refill;
import io.github.bucket4j.distributed.proxy.ProxyManager;
import io.github.bucket4j.local.LocalBucket;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.function.Supplier;

/**
 * Rate Limiting Configuration using Bucket4j
 * 
 * Implements Token Bucket algorithm to prevent abuse
 * 
 * Configuration:
 * - General API: 100 requests per minute per IP
 * - Login endpoint: 5 attempts per minute per IP
 * - Refresh endpoint: 20 requests per minute per IP
 * 
 * @author Ulises BGZ
 */
@Configuration
public class RateLimitConfig {

    /**
     * Cache for storing rate limit buckets per IP address
     * Uses Caffeine for high-performance caching
     */
    @Bean
    public LoadingCache<String, Bucket> bucketCache() {
        return Caffeine.newBuilder()
            .maximumSize(10_000) // Max 10k IPs cached
            .expireAfterAccess(Duration.ofMinutes(10)) // Evict after 10 min inactivity
            .build(this::createNewBucket);
    }

    /**
     * Create a new bucket with rate limit configuration
     * 
     * Default: 100 requests per minute
     * 
     * @param key IP address or identifier
     * @return New Bucket with configured limits
     */
    private Bucket createNewBucket(String key) {
        Bandwidth limit = Bandwidth.classic(
            100, // capacity
            Refill.intervally(100, Duration.ofMinutes(1)) // refill 100 tokens every minute
        );
        return Bucket.builder()
            .addLimit(limit)
            .build();
    }

    /**
     * Create bucket for login endpoint (stricter limit)
     * 
     * @return Bucket with 5 attempts per minute
     */
    public Bucket createLoginBucket() {
        Bandwidth limit = Bandwidth.classic(
            5, // capacity: 5 attempts
            Refill.intervally(5, Duration.ofMinutes(1)) // refill 5 tokens every minute
        );
        return Bucket.builder()
            .addLimit(limit)
            .build();
    }

    /**
     * Cache for login endpoint buckets (stricter limits)
     */
    @Bean
    public LoadingCache<String, Bucket> loginBucketCache() {
        return Caffeine.newBuilder()
            .maximumSize(10_000)
            .expireAfterAccess(Duration.ofMinutes(10))
            .build(key -> createLoginBucket());
    }

    /**
     * Create bucket for refresh endpoint
     * 
     * @return Bucket with 20 attempts per minute
     */
    public Bucket createRefreshBucket() {
        Bandwidth limit = Bandwidth.classic(
            20, // capacity: 20 attempts
            Refill.intervally(20, Duration.ofMinutes(1)) // refill 20 tokens every minute
        );
        return Bucket.builder()
            .addLimit(limit)
            .build();
    }

    /**
     * Cache for refresh endpoint buckets
     */
    @Bean
    public LoadingCache<String, Bucket> refreshBucketCache() {
        return Caffeine.newBuilder()
            .maximumSize(10_000)
            .expireAfterAccess(Duration.ofMinutes(10))
            .build(key -> createRefreshBucket());
    }
}
