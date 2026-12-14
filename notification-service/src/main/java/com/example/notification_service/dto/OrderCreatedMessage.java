package com.example.notification_service.dto;

import java.math.BigDecimal;
import java.time.Instant;

// Data transfer object for order created events
public record OrderCreatedMessage(
    Long orderId,
    Long productId,
    String productName,
    Integer quantity,
    BigDecimal totalPrice,
    Instant createdAt
) {}
