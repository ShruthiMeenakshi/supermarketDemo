package com.supermarket.store.cart.dto;

import jakarta.validation.constraints.Positive;

public record CartQuantityRequest(@Positive int quantity) {
}
