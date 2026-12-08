package com.naresh.ratelimiter.limiter;

import com.naresh.ratelimiter.RateLimiterApplication;
import com.naresh.ratelimiter.domain.RateLimitPlan;
import com.naresh.ratelimiter.dto.RateLimitResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(classes = RateLimiterApplication.class)
class RateLimiterIT {

    @Container
    static GenericContainer<?> redis = new GenericContainer<>(DockerImageName.parse("redis:7"))
            .withExposedPorts(6379);

    @DynamicPropertySource
    static void redisProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.redis.host", redis::getHost);
        registry.add("spring.data.redis.port", () -> redis.getMappedPort(6379));
    }

    @Autowired
    private RedisRateLimiter rateLimiter;

    @Test
    void enforcesFixedWindowLimit() {
        int limit = RateLimitPlan.FREE.getLimit();

        for (int i = 0; i < limit; i++) {
            RateLimitResult result = rateLimiter.tryConsume("it-key", RateLimitPlan.FREE);
            assertThat(result.allowed()).as("request %d should be allowed", i + 1).isTrue();
        }

        RateLimitResult blocked = rateLimiter.tryConsume("it-key", RateLimitPlan.FREE);
        assertThat(blocked.allowed()).isFalse();
        assertThat(blocked.remaining()).isZero();
    }
}
