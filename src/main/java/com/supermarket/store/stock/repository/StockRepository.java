package com.supermarket.store.stock.repository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.supermarket.store.stock.entity.Stock;

public interface StockRepository extends JpaRepository<Stock, Long> {

    Optional<Stock> findByProductId(Long productId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select stock from Stock stock where stock.product.id = :productId")
    Optional<Stock> findByProductIdForUpdate(@Param("productId") Long productId);

    @Query("select stock from Stock stock where stock.quantity <= stock.reorderLevel")
    List<Stock> findLowStock();
}
