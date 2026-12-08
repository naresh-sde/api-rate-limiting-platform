package com.naresh.ratelimiter.exception;

public class InvalidApiKeyException extends RuntimeException {

    public InvalidApiKeyException(String apiKey) {
        super("Invalid API key: " + apiKey);
    }
}
