package com.supermarket.store.cart.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.supermarket.store.cart.dto.CartItemResponse;
import com.supermarket.store.cart.dto.CartResponse;
import com.supermarket.store.cart.entity.Cart;
import com.supermarket.store.cart.entity.CartItem;
import com.supermarket.store.cart.entity.CartStatus;
import com.supermarket.store.cart.repository.CartRepository;
import com.supermarket.store.exception.ConflictException;
import com.supermarket.store.exception.ResourceNotFoundException;
import com.supermarket.store.grocery.entity.Product;
import com.supermarket.store.grocery.repository.ProductRepository;
import com.supermarket.store.stock.entity.Stock;
import com.supermarket.store.stock.repository.StockRepository;

@Service
@Transactional
public class CartService {

    private final CartRepository carts;
    private final ProductRepository products;
    private final StockRepository stocks;

    public CartService(CartRepository carts, ProductRepository products, StockRepository stocks) {
        this.carts = carts;
        this.products = products;
        this.stocks = stocks;
    }

    public CartResponse create() {
        return toResponse(carts.save(new Cart()));
    }

    @Transactional(readOnly = true)
    public List<CartResponse> findAll() {
        return carts.findAll().stream().map(CartService::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CartResponse findById(Long id) {
        Cart cart = carts.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cart " + id + " was not found"));
        return toResponse(cart);
    }

    @Transactional(readOnly = true)
    public CartResponse findOpenCart(UUID token) {
        return toResponse(getOpenCart(token));
    }

    public CartResponse addItem(UUID token, Long productId, int quantity) {
        Cart cart = getOpenCartForUpdate(token);
        Product product = products.findById(productId)
                .filter(Product::isActive)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Active product " + productId + " was not found"));
        Stock stock = stocks.findByProductId(productId)
                .orElseThrow(() -> new ConflictException("Product has no stock record"));

        CartItem item = cart.getItems().stream()
                .filter(existing -> existing.getProduct().getId().equals(productId))
                .findFirst().orElse(null);
        long resultingQuantity = (long) quantity + (item == null ? 0 : item.getQuantity());
        if (resultingQuantity > stock.getQuantity()) {
            throw new ConflictException("Requested quantity exceeds available stock");
        }
        if (item == null) {
            item = new CartItem();
            item.setProduct(product);
            item.setQuantity(quantity);
            item.setUnitPrice(product.getPrice());
            cart.addItem(item);
        } else {
            item.setQuantity(Math.toIntExact(resultingQuantity));
            item.setUnitPrice(product.getPrice());
        }
        return toResponse(carts.save(cart));
    }

    public CartResponse updateItem(UUID token, Long productId, int quantity) {
        Cart cart = getOpenCartForUpdate(token);
        CartItem item = findItem(cart, productId);
        Stock stock = stocks.findByProductId(productId)
                .orElseThrow(() -> new ConflictException("Product has no stock record"));
        if (quantity > stock.getQuantity()) {
            throw new ConflictException("Requested quantity exceeds available stock");
        }
        item.setQuantity(quantity);
        return toResponse(carts.save(cart));
    }

    public CartResponse removeItem(UUID token, Long productId) {
        Cart cart = getOpenCartForUpdate(token);
        cart.removeItem(findItem(cart, productId));
        return toResponse(carts.save(cart));
    }

    private Cart getOpenCart(UUID token) {
        return carts.findByCartTokenAndStatus(token, CartStatus.OPEN)
                .orElseThrow(() -> new ResourceNotFoundException("Open cart " + token + " was not found"));
    }

    private Cart getOpenCartForUpdate(UUID token) {
        return carts.findByCartTokenAndStatusForUpdate(token, CartStatus.OPEN)
                .orElseThrow(() -> new ResourceNotFoundException("Open cart " + token + " was not found"));
    }

    private static CartItem findItem(Cart cart, Long productId) {
        return cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product " + productId + " is not in this cart"));
    }

    private static CartResponse toResponse(Cart cart) {
        List<CartItemResponse> items = cart.getItems().stream().map(item -> {
            BigDecimal lineTotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            return new CartItemResponse(
                    item.getId(), item.getProduct().getId(), item.getProduct().getSku(),
                    item.getProduct().getName(), item.getQuantity(), item.getUnitPrice(), lineTotal);
        }).toList();
        BigDecimal total = items.stream().map(CartItemResponse::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartResponse(
                cart.getId(), cart.getCartToken(), cart.getStatus(), items, total,
                cart.getCreatedAt(), cart.getUpdatedAt());
    }
}
