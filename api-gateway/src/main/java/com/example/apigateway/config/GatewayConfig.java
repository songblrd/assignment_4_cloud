package com.example.apigateway.config;

import java.util.List;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

// routes every external request by path to a service found through Eureka (lb://name),
// and configures CORS once, here, for the whole system
@Configuration
public class GatewayConfig {

    // services still send their own CORS headers -- keep one copy so the browser doesn't reject duplicates
    private static final String CORS_HEADERS = "Access-Control-Allow-Origin Access-Control-Allow-Credentials";

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {
        return builder.routes()
            .route("product-service", r -> r.path("/api/products/**", "/api/products")
                .filters(f -> f.dedupeResponseHeader(CORS_HEADERS, "RETAIN_UNIQUE"))
                .uri("lb://product-service"))
            .route("inventory-service", r -> r.path("/api/inventory/**", "/api/inventory")
                .filters(f -> f.dedupeResponseHeader(CORS_HEADERS, "RETAIN_UNIQUE"))
                .uri("lb://inventory-service"))
            .route("cart-service", r -> r.path("/api/carts/**", "/api/carts")
                .filters(f -> f.dedupeResponseHeader(CORS_HEADERS, "RETAIN_UNIQUE"))
                .uri("lb://cart-service"))
            .route("order-service", r -> r.path("/api/orders/**", "/api/orders")
                .filters(f -> f.dedupeResponseHeader(CORS_HEADERS, "RETAIN_UNIQUE"))
                .uri("lb://order-service"))
            .route("notification-service", r -> r.path("/api/notifications/**", "/api/notifications")
                .filters(f -> f.dedupeResponseHeader(CORS_HEADERS, "RETAIN_UNIQUE"))
                .uri("lb://notification-service"))
            .build();
    }

    // the storefront (port 3000) may call the gateway -- PATCH included for /api/notifications/{id}/read
    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:3000"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return new CorsWebFilter(source);
    }
}
