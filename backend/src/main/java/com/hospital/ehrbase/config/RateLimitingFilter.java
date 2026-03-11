package com.hospital.ehrbase.config;

import com.github.benmanes.caffeine.cache.LoadingCache;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Rate Limiting Filter using Bucket4j
 * 
 * Intercepts HTTP requests and applies rate limiting based on:
 * - IP address
 * - Endpoint (different limits for login, refresh, etc.)
 * 
 * Returns 429 Too Many Requests when limit is exceeded
 * Includes headers: X-Rate-Limit-Remaining, X-Rate-Limit-Retry-After-Seconds
 * 
 * @author Ulises BGZ
 */
@Component
@Order(1) // Execute first in filter chain
@Slf4j
public class RateLimitingFilter implements Filter {

    @Autowired
    @Qualifier("bucketCache")
    private LoadingCache<String, Bucket> generalBucketCache;

    @Autowired
    @Qualifier("loginBucketCache")
    private LoadingCache<String, Bucket> loginBucketCache;

    @Autowired
    @Qualifier("refreshBucketCache")
    private LoadingCache<String, Bucket> refreshBucketCache;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String clientIp = getClientIP(httpRequest);
        String requestUri = httpRequest.getRequestURI();
        
        // Select appropriate bucket based on endpoint
        Bucket bucket = selectBucket(clientIp, requestUri);
        
        // Try to consume 1 token from the bucket
        ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);

        if (probe.isConsumed()) {
            // Request allowed - add rate limit headers
            httpResponse.addHeader("X-Rate-Limit-Remaining", String.valueOf(probe.getRemainingTokens()));
            
            log.debug("Rate limit check passed for IP: {} on endpoint: {} (remaining: {})",
                     clientIp, requestUri, probe.getRemainingTokens());
            
            chain.doFilter(request, response);
        } else {
            // Rate limit exceeded
            long waitForRefill = probe.getNanosToWaitForRefill() / 1_000_000_000; // Convert to seconds
            
            httpResponse.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            httpResponse.addHeader("X-Rate-Limit-Retry-After-Seconds", String.valueOf(waitForRefill));
            httpResponse.setContentType("application/json");
            
            String jsonResponse = String.format(
                "{\"error\":\"Too Many Requests\",\"message\":\"Rate limit exceeded. Please try again in %d seconds.\",\"status\":429}",
                waitForRefill
            );
            
            httpResponse.getWriter().write(jsonResponse);
            
            log.warn("Rate limit exceeded for IP: {} on endpoint: {} (retry after: {}s)",
                    clientIp, requestUri, waitForRefill);
        }
    }

    /**
     * Select the appropriate bucket based on the request URI
     * 
     * @param clientIp Client IP address
     * @param requestUri Request URI
     * @return Appropriate Bucket for the endpoint
     */
    private Bucket selectBucket(String clientIp, String requestUri) {
        // Login endpoint has stricter limits (5/min)
        if (requestUri.contains("/auth/login")) {
            return loginBucketCache.get(clientIp);
        }
        
        // Refresh endpoint has moderate limits (20/min)
        if (requestUri.contains("/auth/refresh")) {
            return refreshBucketCache.get(clientIp);
        }
        
        // Default general limit (100/min)
        return generalBucketCache.get(clientIp);
    }

    /**
     * Extract client IP address from request
     * Handles X-Forwarded-For header for proxy/load balancer scenarios
     * 
     * @param request HTTP request
     * @return Client IP address
     */
    private String getClientIP(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null || xfHeader.isEmpty()) {
            return request.getRemoteAddr();
        }
        // X-Forwarded-For may contain multiple IPs, take the first one
        return xfHeader.split(",")[0].trim();
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        log.info("Rate Limiting Filter initialized with Bucket4j");
    }

    @Override
    public void destroy() {
        log.info("Rate Limiting Filter destroyed");
    }
}
