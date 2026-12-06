package com.supermarket.store.billing.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import com.supermarket.store.billing.entity.PaymentStatus;

public record InvoiceResponse(
        Long id,
        UUID invoiceNumber,
        Long orderId,
        UUID orderNumber,
        BigDecimal amount,
        PaymentStatus paymentStatus,
        String paymentReference,
        LocalDateTime issuedAt,
        LocalDateTime paidAt) {
}
