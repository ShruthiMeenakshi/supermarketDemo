package com.supermarket.store.stock.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.supermarket.store.exception.ResourceNotFoundException;
import com.supermarket.store.grocery.entity.Product;
import com.supermarket.store.grocery.repository.ProductRepository;
import com.supermarket.store.stock.dto.StockRequest;
import com.supermarket.store.stock.dto.StockResponse;
import com.supermarket.store.stock.entity.Stock;
import com.supermarket.store.stock.repository.StockRepository;

@Service
@Transactional
public class StockService {

    private final StockRepository stocks;
    private final ProductRepository products;

    public StockService(StockRepository stocks, ProductRepository products) {
        this.stocks = stocks;
        this.products = products;
    }

    @Transactional(readOnly = true)
    public List<StockResponse> findAll() {
        return stocks.findAll().stream().map(StockService::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public StockResponse findByProductId(Long productId) {
        return toResponse(getStock(productId));
    }

    @Transactional(readOnly = true)
    public List<StockResponse> findLowStock() {
        return stocks.findLowStock().stream().map(StockService::toResponse).toList();
    }

    public StockResponse createOrUpdate(StockRequest request) {
        Product product = products.findById(request.productId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product " + request.productId() + " was not found"));
        Stock stock = stocks.findByProductId(request.productId()).orElseGet(Stock::new);
        stock.setProduct(product);
        stock.setQuantity(request.quantity());
        stock.setReorderLevel(request.reorderLevel());
        return toResponse(stocks.save(stock));
    }

    private Stock getStock(Long productId) {
        return stocks.findByProductId(productId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Stock record for product " + productId + " was not found"));
    }

    private static StockResponse toResponse(Stock stock) {
        return new StockResponse(
                stock.getId(), stock.getProduct().getId(), stock.getProduct().getSku(),
                stock.getProduct().getName(), stock.getQuantity(), stock.getReorderLevel(),
                stock.getQuantity() <= stock.getReorderLevel(), stock.getUpdatedAt());
    }
}
