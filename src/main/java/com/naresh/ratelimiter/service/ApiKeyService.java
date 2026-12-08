package com.naresh.ratelimiter.service;

import com.naresh.ratelimiter.domain.RateLimitPlan;
import com.naresh.ratelimiter.dto.ApiKeyResponse;

public interface ApiKeyService {

    ApiKeyResponse register(RateLimitPlan plan);

    RateLimitPlan resolve(String apiKey);
}
