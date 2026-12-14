package com.example.order_service.dto;

import java.math.BigDecimal;
import java.util.List;

// event contract -- agreed with notification-service
public record OrderPlacedEvent(
    String eventType,
    List<Long> orderIds,
    Long cartId,          // null: cart-service doesn't send its id to order-service
    BigDecimal total,
    String occurredAt     // ISO-8601 timestamp
) {}