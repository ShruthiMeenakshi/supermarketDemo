package com.supermarket.store.billing.dto;

import com.supermarket.store.billing.entity.PaymentStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PaymentUpdateRequest(
        @NotNull PaymentStatus paymentStatus,
        @Size(max = 120) String paymentReference) {
}
