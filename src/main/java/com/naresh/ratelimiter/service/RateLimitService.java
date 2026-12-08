package com.naresh.ratelimiter.service;

import com.naresh.ratelimiter.dto.RateLimitResult;
import com.naresh.ratelimiter.dto.UsageResponse;

public interface RateLimitService {

    RateLimitResult checkAndConsume(String apiKey);

    UsageResponse usage(String apiKey);
}
