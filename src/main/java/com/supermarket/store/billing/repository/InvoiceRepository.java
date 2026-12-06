package com.supermarket.store.billing.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.supermarket.store.billing.entity.Invoice;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    Optional<Invoice> findByInvoiceNumber(UUID invoiceNumber);

    Optional<Invoice> findByOrderId(Long orderId);
}
