package com.naresh.ratelimiter.dto;

import com.naresh.ratelimiter.domain.RateLimitPlan;
import jakarta.validation.constraints.NotNull;

public record CreateApiKeyRequest(
        @NotNull RateLimitPlan plan
) {
}
