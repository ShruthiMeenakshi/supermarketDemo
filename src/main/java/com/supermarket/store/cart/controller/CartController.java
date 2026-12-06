package com.supermarket.store.cart.controller;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.supermarket.store.cart.dto.CartItemRequest;
import com.supermarket.store.cart.dto.CartQuantityRequest;
import com.supermarket.store.cart.dto.CartResponse;
import com.supermarket.store.cart.service.CartService;
import com.supermarket.store.order.dto.OrderResponse;
import com.supermarket.store.order.service.OrderService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/carts")
public class CartController {

    private final CartService carts;
    private final OrderService orders;

    public CartController(CartService carts, OrderService orders) {
        this.carts = carts;
        this.orders = orders;
    }

    @PostMapping
    public ResponseEntity<CartResponse> create() {
        CartResponse response = carts.create();
        return ResponseEntity.created(URI.create("/api/carts/" + response.cartToken())).body(response);
    }

    @GetMapping
    public List<CartResponse> findAll() {
        return carts.findAll();
    }

    @GetMapping("/id/{id}")
    public CartResponse findById(@PathVariable Long id) {
        return carts.findById(id);
    }

    @GetMapping("/{cartToken}")
    public CartResponse findOpenCart(@PathVariable UUID cartToken) {
        return carts.findOpenCart(cartToken);
    }

    @PostMapping("/{cartToken}/items")
    public CartResponse addItem(
            @PathVariable UUID cartToken, @Valid @RequestBody CartItemRequest request) {
        return carts.addItem(cartToken, request.productId(), request.quantity());
    }

    @PutMapping("/{cartToken}/items/{productId}")
    public CartResponse updateItem(
            @PathVariable UUID cartToken,
            @PathVariable Long productId,
            @Valid @RequestBody CartQuantityRequest request) {
        return carts.updateItem(cartToken, productId, request.quantity());
    }

    @DeleteMapping("/{cartToken}/items/{productId}")
    public CartResponse removeItem(
            @PathVariable UUID cartToken, @PathVariable Long productId) {
        return carts.removeItem(cartToken, productId);
    }

    @PostMapping("/{cartToken}/checkout")
    public OrderResponse checkout(@PathVariable UUID cartToken) {
        return orders.checkout(cartToken);
    }
}
