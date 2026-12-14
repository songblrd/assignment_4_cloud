package com.example.inventory_service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ReserveRequest(
    @NotNull(message = "Product id cannot be empty")
    @Positive(message = "Product id must be greater than 0")
    Long productId,

    @NotNull(message = "Quantity cannot be empty")
    @Min(value = 1, message = "Quantity must be at least 1")
    Integer quantity
) {}
