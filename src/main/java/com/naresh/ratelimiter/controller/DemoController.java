package com.naresh.ratelimiter.controller;

import com.naresh.ratelimiter.constant.ApiPaths;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping(ApiPaths.PROTECTED)
public class DemoController {

    @GetMapping("/resource")
    public Map<String, Object> protectedResource() {
        return Map.of(
                "message", "You have accessed a rate-limited resource",
                "servedAt", Instant.now().toString());
    }
}
