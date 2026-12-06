package com.supermarket.store.order.dto;

import com.supermarket.store.order.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record OrderStatusRequest(@NotNull OrderStatus status) {
}
