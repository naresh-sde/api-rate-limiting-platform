package com.naresh.ratelimiter.dto;

public record UsageResponse(
        String apiKey,
        String plan,
        int limit,
        long used,
        long remaining,
        long windowSeconds
) {
}
