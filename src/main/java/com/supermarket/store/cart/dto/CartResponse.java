package com.supermarket.store.cart.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.supermarket.store.cart.entity.CartStatus;

public record CartResponse(
        Long id,
        UUID cartToken,
        CartStatus status,
        List<CartItemResponse> items,
        BigDecimal total,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}
