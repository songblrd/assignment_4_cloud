package com.example.order_service.exception;

// thrown when a downstream service is down or its circuit breaker is open
public class ServiceUnavailableException extends RuntimeException {
    public ServiceUnavailableException(String message) {
        super(message);
    }
}