package com.naresh.ratelimiter.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.naresh.ratelimiter.constant.ApiPaths;
import com.naresh.ratelimiter.dto.RateLimitResult;
import com.naresh.ratelimiter.exception.InvalidApiKeyException;
import com.naresh.ratelimiter.service.RateLimitService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class RateLimitFilter extends OncePerRequestFilter {

    private static final String API_KEY_HEADER = "X-API-Key";

    private final RateLimitService rateLimitService;
    private final ObjectMapper objectMapper;

    public RateLimitFilter(RateLimitService rateLimitService, ObjectMapper objectMapper) {
        this.rateLimitService = rateLimitService;
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (!request.getRequestURI().startsWith(ApiPaths.PROTECTED)) {
            filterChain.doFilter(request, response);
            return;
        }

        String apiKey = request.getHeader(API_KEY_HEADER);
        if (apiKey == null || apiKey.isBlank()) {
            writeProblem(response, HttpStatus.UNAUTHORIZED, "Missing X-API-Key header");
            return;
        }

        try {
            RateLimitResult result = rateLimitService.checkAndConsume(apiKey);
            response.setHeader("X-RateLimit-Limit", String.valueOf(result.limit()));
            response.setHeader("X-RateLimit-Remaining", String.valueOf(result.remaining()));
            response.setHeader("X-RateLimit-Reset", String.valueOf(result.retryAfterMillis() / 1000));

            if (!result.allowed()) {
                response.setHeader("Retry-After", String.valueOf(Math.max(result.retryAfterMillis() / 1000, 1)));
                writeProblem(response, HttpStatus.TOO_MANY_REQUESTS, "Rate limit exceeded. Try again later.");
                return;
            }

            filterChain.doFilter(request, response);
        } catch (InvalidApiKeyException ex) {
            writeProblem(response, HttpStatus.UNAUTHORIZED, "Invalid API key");
        }
    }

    private void writeProblem(HttpServletResponse response, HttpStatus status, String detail) throws IOException {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(status.getReasonPhrase());
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        objectMapper.writeValue(response.getOutputStream(), problem);
    }
}
