package com.example.order_service.client;

import java.util.List;
import org.springframework.stereotype.Component;
import com.example.order_service.dto.OrderRequest;
import com.example.order_service.dto.ProductResponse;
import com.example.order_service.exception.ServiceUnavailableException;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

// wraps each Feign call in a Resilience4j circuit breaker
// fallback overloads: 4xx is rethrown (service is healthy, just said no), anything else -> 503
@Component
public class ResilientClients {

    private final ProductClient productClient;
    private final InventoryClient inventoryClient;

    public ResilientClients(ProductClient productClient, InventoryClient inventoryClient) {
        this.productClient = productClient;
        this.inventoryClient = inventoryClient;
    }

    @CircuitBreaker(name = "productService", fallbackMethod = "productFallback")
    public ProductResponse getProduct(Long id) {
        return productClient.getProduct(id);
    }

    // 404 -- product doesn't exist, not an outage
    private ProductResponse productFallback(Long id, FeignException.NotFound ex) {
        throw ex;
    }

    // down, timed out, or breaker open
    private ProductResponse productFallback(Long id, Throwable ex) {
        throw new ServiceUnavailableException("Product service is unavailable. Please try again shortly.");
    }

    @CircuitBreaker(name = "inventoryService", fallbackMethod = "inventoryFallback")
    public void reserve(List<OrderRequest> lines) {
        inventoryClient.reserve(lines);
    }

    // 409 -- out of stock is a normal answer, not an outage
    private void inventoryFallback(List<OrderRequest> lines, FeignException.Conflict ex) {
        throw ex;
    }

    private void inventoryFallback(List<OrderRequest> lines, Throwable ex) {
        throw new ServiceUnavailableException("Inventory service is unavailable. Please try again shortly.");
    }
}