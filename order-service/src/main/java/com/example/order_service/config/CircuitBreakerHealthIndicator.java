package com.example.order_service.config;

import java.util.Map;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;

// shows each circuit breaker's state (CLOSED / OPEN / HALF_OPEN) under /actuator/health
// written by hand because resilience4j's own indicator targets Spring Boot 3, not 4
@Component("circuitBreakers")
public class CircuitBreakerHealthIndicator implements HealthIndicator {

    private final CircuitBreakerRegistry registry;

    public CircuitBreakerHealthIndicator(CircuitBreakerRegistry registry) {
        this.registry = registry;
    }

    @Override
    public Health health() {
        // order-service itself stays UP even when a breaker is OPEN -- that's the breaker doing its job
        Health.Builder builder = Health.up();
        for (CircuitBreaker cb : registry.getAllCircuitBreakers()) {
            builder.withDetail(cb.getName(), Map.of(
                "state", cb.getState().name(),
                "failureRate", cb.getMetrics().getFailureRate() + "%",
                "failedCalls", cb.getMetrics().getNumberOfFailedCalls()
            ));
        }
        return builder.build();
    }
}
