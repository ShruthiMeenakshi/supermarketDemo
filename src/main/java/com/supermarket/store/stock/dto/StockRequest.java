package com.supermarket.store.stock.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record StockRequest(
        @NotNull @Positive Long productId,
        @PositiveOrZero int quantity,
        @PositiveOrZero int reorderLevel) {
}
