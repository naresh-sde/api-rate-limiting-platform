package com.naresh.ratelimiter.limiter;

import com.naresh.ratelimiter.domain.RateLimitPlan;
import com.naresh.ratelimiter.dto.RateLimitResult;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RedisRateLimiter {

    private static final String KEY_PREFIX = "ratelimit:";

    private static final DefaultRedisScript<List> SCRIPT = new DefaultRedisScript<>();

    static {
        SCRIPT.setScriptText("""
                local current = redis.call('INCR', KEYS[1])
                if current == 1 then
                    redis.call('PEXPIRE', KEYS[1], ARGV[2])
                end
                local remaining = tonumber(ARGV[1]) - current
                local ttl = redis.call('PTTL', KEYS[1])
                if ttl < 0 then
                    ttl = tonumber(ARGV[2])
                end
                if remaining < 0 then
                    return {0, 0, ttl}
                end
                return {1, remaining, ttl}
                """);
        SCRIPT.setResultType(List.class);
    }

    private final StringRedisTemplate redisTemplate;

    public RedisRateLimiter(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public RateLimitResult tryConsume(String apiKey, RateLimitPlan plan) {
        List<?> result = redisTemplate.execute(
                SCRIPT,
                List.of(KEY_PREFIX + apiKey),
                String.valueOf(plan.getLimit()),
                String.valueOf(plan.getWindow().toMillis()));

        long allowed = toLong(result, 0);
        long remaining = toLong(result, 1);
        long ttl = toLong(result, 2);

        return new RateLimitResult(allowed == 1L, remaining, plan.getLimit(), ttl);
    }

    public long currentUsage(String apiKey) {
        String value = redisTemplate.opsForValue().get(KEY_PREFIX + apiKey);
        return value == null ? 0L : Long.parseLong(value);
    }

    private long toLong(List<?> result, int index) {
        if (result == null || result.size() <= index) {
            return 0L;
        }
        Object value = result.get(index);
        return value instanceof Number number ? number.longValue() : Long.parseLong(String.valueOf(value));
    }
}
