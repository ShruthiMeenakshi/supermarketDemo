package com.supermarket.store.grocery.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.supermarket.store.grocery.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
