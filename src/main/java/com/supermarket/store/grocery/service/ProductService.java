package com.supermarket.store.grocery.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.supermarket.store.exception.ResourceNotFoundException;
import com.supermarket.store.grocery.dto.ProductRequest;
import com.supermarket.store.grocery.dto.ProductResponse;
import com.supermarket.store.grocery.entity.Category;
import com.supermarket.store.grocery.entity.Product;
import com.supermarket.store.grocery.repository.CategoryRepository;
import com.supermarket.store.grocery.repository.ProductRepository;

@Service
@Transactional
public class ProductService {

    private final ProductRepository products;
    private final CategoryRepository categories;

    public ProductService(ProductRepository products, CategoryRepository categories) {
        this.products = products;
        this.categories = categories;
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findAll(boolean activeOnly) {
        List<Product> results = activeOnly ? products.findByActiveTrue() : products.findAll();
        return results.stream().map(ProductService::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        return toResponse(getProduct(id));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findByCategory(Long categoryId) {
        if (!categories.existsById(categoryId)) {
            throw new ResourceNotFoundException("Category " + categoryId + " was not found");
        }
        return products.findByCategoryIdAndActiveTrue(categoryId).stream()
                .map(ProductService::toResponse).toList();
    }

    public ProductResponse create(ProductRequest request) {
        Product product = new Product();
        apply(product, request);
        return toResponse(products.save(product));
    }

    public ProductResponse update(Long id, ProductRequest request) {
        Product product = getProduct(id);
        apply(product, request);
        return toResponse(products.save(product));
    }

    public void delete(Long id) {
        Product product = getProduct(id);
        product.setActive(false);
    }

    private Product getProduct(Long id) {
        return products.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product " + id + " was not found"));
    }

    private void apply(Product product, ProductRequest request) {
        Category category = categories.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category " + request.categoryId() + " was not found"));
        product.setSku(request.sku().trim());
        product.setName(request.name().trim());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setCategory(category);
        product.setActive(request.active());
    }

    private static ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(), product.getSku(), product.getName(), product.getDescription(),
                product.getPrice(), product.getCategory().getId(), product.getCategory().getName(),
                product.isActive());
    }
}
