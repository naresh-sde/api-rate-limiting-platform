package com.naresh.ratelimiter.service.impl;

import com.naresh.ratelimiter.domain.RateLimitPlan;
import com.naresh.ratelimiter.dto.RateLimitResult;
import com.naresh.ratelimiter.dto.UsageResponse;
import com.naresh.ratelimiter.limiter.RedisRateLimiter;
import com.naresh.ratelimiter.service.ApiKeyService;
import com.naresh.ratelimiter.service.RateLimitService;
import org.springframework.stereotype.Service;

@Service
public class RateLimitServiceImpl implements RateLimitService {

    private final RedisRateLimiter limiter;
    private final ApiKeyService apiKeyService;

    public RateLimitServiceImpl(RedisRateLimiter limiter, ApiKeyService apiKeyService) {
        this.limiter = limiter;
        this.apiKeyService = apiKeyService;
    }

    @Override
    public RateLimitResult checkAndConsume(String apiKey) {
        RateLimitPlan plan = apiKeyService.resolve(apiKey);
        return limiter.tryConsume(apiKey, plan);
    }

    @Override
    public UsageResponse usage(String apiKey) {
        RateLimitPlan plan = apiKeyService.resolve(apiKey);
        long used = limiter.currentUsage(apiKey);
        long remaining = Math.max(plan.getLimit() - used, 0);
        return new UsageResponse(apiKey, plan.name(), plan.getLimit(), used, remaining, plan.getWindow().toSeconds());
    }
}
