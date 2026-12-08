package com.naresh.ratelimiter.controller;

import com.naresh.ratelimiter.constant.ApiPaths;
import com.naresh.ratelimiter.dto.UsageResponse;
import com.naresh.ratelimiter.service.RateLimitService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.USAGE)
public class UsageController {

    private final RateLimitService rateLimitService;

    public UsageController(RateLimitService rateLimitService) {
        this.rateLimitService = rateLimitService;
    }

    @GetMapping("/{apiKey}")
    public UsageResponse usage(@PathVariable String apiKey) {
        return rateLimitService.usage(apiKey);
    }
}
