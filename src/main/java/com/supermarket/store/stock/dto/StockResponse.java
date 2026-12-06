package com.supermarket.store.stock.dto;

import java.time.LocalDateTime;

public record StockResponse(
        Long id,
        Long productId,
        String productSku,
        String productName,
        int quantity,
        int reorderLevel,
        boolean lowStock,
        LocalDateTime updatedAt) {
}
