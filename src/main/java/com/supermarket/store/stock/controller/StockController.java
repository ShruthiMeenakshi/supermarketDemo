package com.supermarket.store.stock.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.supermarket.store.stock.dto.StockRequest;
import com.supermarket.store.stock.dto.StockResponse;
import com.supermarket.store.stock.service.StockService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/stock")
public class StockController {

    private final StockService stocks;

    public StockController(StockService stocks) {
        this.stocks = stocks;
    }

    @GetMapping
    public List<StockResponse> findAll() {
        return stocks.findAll();
    }

    @GetMapping("/low")
    public List<StockResponse> findLowStock() {
        return stocks.findLowStock();
    }

    @GetMapping("/product/{productId}")
    public StockResponse findByProductId(@PathVariable Long productId) {
        return stocks.findByProductId(productId);
    }

    @PutMapping
    public StockResponse createOrUpdate(@Valid @RequestBody StockRequest request) {
        return stocks.createOrUpdate(request);
    }
}
