package com.naresh.ratelimiter.dto;

public record RateLimitResult(
        boolean allowed,
        long remaining,
        int limit,
        long retryAfterMillis
) {
}
