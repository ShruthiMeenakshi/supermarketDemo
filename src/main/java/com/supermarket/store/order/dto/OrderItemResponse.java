package com.supermarket.store.order.dto;

import java.math.BigDecimal;

public record OrderItemResponse(
        Long id,
        String productSku,
        String productName,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal) {
}
