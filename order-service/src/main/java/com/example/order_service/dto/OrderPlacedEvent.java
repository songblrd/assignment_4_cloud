package com.example.order_service.dto;

import java.math.BigDecimal;

// event contract -- must match notification-service's OrderCreatedMessage.
// one event per saved order (a multi-line checkout creates one notification per order)
public record OrderPlacedEvent(
    Long orderId,
    Long productId,
    String productName,
    Integer quantity,
    BigDecimal totalPrice,
    String createdAt      // ISO-8601 timestamp, e.g. 2026-12-13T22:40:00Z
) {}
