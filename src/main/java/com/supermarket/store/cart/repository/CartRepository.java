package com.supermarket.store.cart.repository;

import java.util.Optional;
import java.util.UUID;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.supermarket.store.cart.entity.Cart;
import com.supermarket.store.cart.entity.CartStatus;

public interface CartRepository extends JpaRepository<Cart, Long> {

    Optional<Cart> findByCartTokenAndStatus(UUID cartToken, CartStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select cart from Cart cart where cart.cartToken = :cartToken and cart.status = :status")
    Optional<Cart> findByCartTokenAndStatusForUpdate(
            @Param("cartToken") UUID cartToken, @Param("status") CartStatus status);
}
