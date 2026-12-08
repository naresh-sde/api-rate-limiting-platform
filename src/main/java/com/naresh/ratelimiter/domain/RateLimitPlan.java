package com.naresh.ratelimiter.domain;

import java.time.Duration;

public enum RateLimitPlan {

    FREE(10, Duration.ofSeconds(60)),
    PRO(100, Duration.ofSeconds(60));

    private final int limit;
    private final Duration window;

    RateLimitPlan(int limit, Duration window) {
        this.limit = limit;
        this.window = window;
    }

    public int getLimit() {
        return limit;
    }

    public Duration getWindow() {
        return window;
    }
}
