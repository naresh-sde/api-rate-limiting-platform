package com.naresh.ratelimiter.service;

import com.naresh.ratelimiter.domain.RateLimitPlan;
import com.naresh.ratelimiter.dto.ApiKeyResponse;
import com.naresh.ratelimiter.exception.InvalidApiKeyException;
import com.naresh.ratelimiter.service.impl.ApiKeyServiceImpl;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ApiKeyServiceImplTest {

    private final ApiKeyServiceImpl service = new ApiKeyServiceImpl();

    @Test
    void resolvesSeededKeys() {
        assertThat(service.resolve("free-key")).isEqualTo(RateLimitPlan.FREE);
        assertThat(service.resolve("pro-key")).isEqualTo(RateLimitPlan.PRO);
    }

    @Test
    void registersAndResolvesNewKey() {
        ApiKeyResponse response = service.register(RateLimitPlan.PRO);

        assertThat(response.apiKey()).startsWith("ak_");
        assertThat(service.resolve(response.apiKey())).isEqualTo(RateLimitPlan.PRO);
    }

    @Test
    void rejectsUnknownKey() {
        assertThatThrownBy(() -> service.resolve("unknown"))
                .isInstanceOf(InvalidApiKeyException.class);
    }
}
