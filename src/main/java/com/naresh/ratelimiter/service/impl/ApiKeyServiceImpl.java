package com.naresh.ratelimiter.service.impl;

import com.naresh.ratelimiter.domain.RateLimitPlan;
import com.naresh.ratelimiter.dto.ApiKeyResponse;
import com.naresh.ratelimiter.exception.InvalidApiKeyException;
import com.naresh.ratelimiter.service.ApiKeyService;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ApiKeyServiceImpl implements ApiKeyService {

    private final Map<String, RateLimitPlan> keys = new ConcurrentHashMap<>();

    public ApiKeyServiceImpl() {
        keys.put("free-key", RateLimitPlan.FREE);
        keys.put("pro-key", RateLimitPlan.PRO);
    }

    @Override
    public ApiKeyResponse register(RateLimitPlan plan) {
        String apiKey = "ak_" + UUID.randomUUID().toString().replace("-", "");
        keys.put(apiKey, plan);
        return new ApiKeyResponse(apiKey, plan.name());
    }

    @Override
    public RateLimitPlan resolve(String apiKey) {
        RateLimitPlan plan = keys.get(apiKey);
        if (plan == null) {
            throw new InvalidApiKeyException(apiKey);
        }
        return plan;
    }
}
