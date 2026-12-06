package com.supermarket.store.billing.service;

import java.util.List;
import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.supermarket.store.billing.dto.InvoiceResponse;
import com.supermarket.store.billing.dto.PaymentUpdateRequest;
import com.supermarket.store.billing.entity.Invoice;
import com.supermarket.store.billing.entity.PaymentStatus;
import com.supermarket.store.billing.repository.InvoiceRepository;
import com.supermarket.store.exception.ConflictException;
import com.supermarket.store.exception.ResourceNotFoundException;

@Service
@Transactional
public class InvoiceService {

    private final InvoiceRepository invoices;

    public InvoiceService(InvoiceRepository invoices) {
        this.invoices = invoices;
    }

    @Transactional(readOnly = true)
    public List<InvoiceResponse> findAll() {
        return invoices.findAll().stream().map(InvoiceService::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public InvoiceResponse findById(Long id) {
        return toResponse(getInvoice(id));
    }

    @Transactional(readOnly = true)
    public InvoiceResponse findByOrderId(Long orderId) {
        Invoice invoice = invoices.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Invoice for order " + orderId + " was not found"));
        return toResponse(invoice);
    }

    @Transactional(readOnly = true)
    public InvoiceResponse findByNumber(UUID invoiceNumber) {
        Invoice invoice = invoices.findByInvoiceNumber(invoiceNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Invoice " + invoiceNumber + " was not found"));
        return toResponse(invoice);
    }

    public InvoiceResponse updatePayment(Long id, PaymentUpdateRequest request) {
        Invoice invoice = getInvoice(id);
        PaymentStatus current = invoice.getPaymentStatus();
        PaymentStatus next = request.paymentStatus();
        if (!isAllowedTransition(current, next)) {
            throw new ConflictException(
                    "Payment cannot transition from " + current + " to " + next);
        }
        invoice.setPaymentStatus(next);
        if (request.paymentReference() != null) {
            invoice.setPaymentReference(request.paymentReference().trim());
        }
        if (next == PaymentStatus.PAID) {
            invoice.setPaidAt(LocalDateTime.now());
        }
        return toResponse(invoices.save(invoice));
    }

    private static boolean isAllowedTransition(PaymentStatus current, PaymentStatus next) {
        if (current == next) {
            return true;
        }
        return switch (current) {
            case UNPAID -> next == PaymentStatus.PENDING;
            case PENDING -> next == PaymentStatus.PAID || next == PaymentStatus.FAILED;
            case FAILED -> next == PaymentStatus.PENDING;
            case PAID -> next == PaymentStatus.REFUNDED;
            case REFUNDED -> false;
        };
    }

    private Invoice getInvoice(Long id) {
        return invoices.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice " + id + " was not found"));
    }

    private static InvoiceResponse toResponse(Invoice invoice) {
        return new InvoiceResponse(
                invoice.getId(), invoice.getInvoiceNumber(), invoice.getOrder().getId(),
                invoice.getOrder().getOrderNumber(), invoice.getAmount(), invoice.getPaymentStatus(),
                invoice.getPaymentReference(), invoice.getIssuedAt(), invoice.getPaidAt());
    }
}
