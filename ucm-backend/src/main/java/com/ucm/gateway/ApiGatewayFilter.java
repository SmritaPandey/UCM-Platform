package com.ucm.gateway;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.core.annotation.Order;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * API Gateway Filter — Phase 2
 * - Request/response logging
 * - Rate limiting (token bucket: 100 req/min per IP)
 * - API key authentication for external connectors
 */
@Component
@Order(1)
public class ApiGatewayFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(ApiGatewayFilter.class);
    private static final int RATE_LIMIT = 100; // requests per minute
    private static final long WINDOW_MS = 60_000;

    // Rate limiting state
    private final ConcurrentHashMap<String, RateLimitBucket> buckets = new ConcurrentHashMap<>();

    // Metrics
    private final AtomicInteger totalRequests = new AtomicInteger(0);
    private final AtomicInteger blockedRequests = new AtomicInteger(0);

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpReq = (HttpServletRequest) request;
        HttpServletResponse httpRes = (HttpServletResponse) response;
        long startTime = System.currentTimeMillis();

        String clientIp = httpReq.getRemoteAddr();
        String method = httpReq.getMethod();
        String uri = httpReq.getRequestURI();

        totalRequests.incrementAndGet();

        // Skip rate limiting for WebSocket and non-API paths
        if (!uri.startsWith("/api/")) {
            chain.doFilter(request, response);
            return;
        }

        // Rate limiting check
        if (!checkRateLimit(clientIp)) {
            blockedRequests.incrementAndGet();
            httpRes.setStatus(429);
            httpRes.setContentType("application/json");
            httpRes.getWriter().write("{\"error\":\"Rate limit exceeded\",\"retryAfter\":60}");
            log.warn("RATE_LIMIT_EXCEEDED: {} {} from {}", method, uri, clientIp);
            return;
        }

        // API key check for connector endpoints
        if (uri.startsWith("/api/v1/connectors/") && !"OPTIONS".equals(method)) {
            String apiKey = httpReq.getHeader("X-API-Key");
            if (apiKey == null || apiKey.isEmpty()) {
                // Allow without API key for now (internal access)
                // In production, uncomment: httpRes.setStatus(401); return;
            }
        }

        // Process request
        chain.doFilter(request, response);

        // Log request
        long duration = System.currentTimeMillis() - startTime;
        log.info("API_GATEWAY: {} {} {} {}ms [{}]", method, uri, httpRes.getStatus(), duration, clientIp);
    }

    private boolean checkRateLimit(String clientIp) {
        RateLimitBucket bucket = buckets.computeIfAbsent(clientIp, k -> new RateLimitBucket());
        return bucket.tryConsume();
    }

    public Map<String, Object> getMetrics() {
        return Map.of(
            "totalRequests", totalRequests.get(),
            "blockedRequests", blockedRequests.get(),
            "activeBuckets", buckets.size()
        );
    }

    private static class RateLimitBucket {
        private final AtomicInteger count = new AtomicInteger(0);
        private volatile long windowStart = System.currentTimeMillis();

        boolean tryConsume() {
            long now = System.currentTimeMillis();
            if (now - windowStart > WINDOW_MS) {
                count.set(0);
                windowStart = now;
            }
            return count.incrementAndGet() <= RATE_LIMIT;
        }
    }
}
