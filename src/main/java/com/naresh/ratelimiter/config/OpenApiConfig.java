package com.naresh.ratelimiter.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI rateLimitOpenApi() {
        return new OpenAPI().info(new Info()
                .title("API Rate Limiting & Usage Metering API")
                .version("v1")
                .description("Per-API-key rate limiting and usage metering backed by Redis")
                .contact(new Contact().name("Naresh Nagula")));
    }
}
