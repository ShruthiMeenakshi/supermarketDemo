package com.supermarket.store.billing.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.supermarket.store.billing.dto.InvoiceResponse;
import com.supermarket.store.billing.dto.PaymentUpdateRequest;
import com.supermarket.store.billing.service.InvoiceService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceService invoices;

    public InvoiceController(InvoiceService invoices) {
        this.invoices = invoices;
    }

    @GetMapping
    public List<InvoiceResponse> findAll() {
        return invoices.findAll();
    }

    @GetMapping("/{id}")
    public InvoiceResponse findById(@PathVariable Long id) {
        return invoices.findById(id);
    }

    @GetMapping("/number/{invoiceNumber}")
    public InvoiceResponse findByNumber(@PathVariable UUID invoiceNumber) {
        return invoices.findByNumber(invoiceNumber);
    }

    @GetMapping("/order/{orderId}")
    public InvoiceResponse findByOrderId(@PathVariable Long orderId) {
        return invoices.findByOrderId(orderId);
    }

    @PatchMapping("/{id}/payment")
    public InvoiceResponse updatePayment(
            @PathVariable Long id, @Valid @RequestBody PaymentUpdateRequest request) {
        return invoices.updatePayment(id, request);
    }
}
