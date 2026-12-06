package com.supermarket.store.order.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.supermarket.store.order.entity.OrderStatus;

public record OrderResponse(
        Long id,
        UUID orderNumber,
        OrderStatus status,
        BigDecimal totalAmount,
        List<OrderItemResponse> items,
        LocalDateTime createdAt) {
}
