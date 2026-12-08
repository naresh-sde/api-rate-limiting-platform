package com.naresh.ratelimiter.dto;

public record ApiKeyResponse(
        String apiKey,
        String plan
) {
}
