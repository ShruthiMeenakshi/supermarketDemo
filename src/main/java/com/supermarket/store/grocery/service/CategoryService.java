package com.supermarket.store.grocery.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.supermarket.store.exception.ResourceNotFoundException;
import com.supermarket.store.grocery.dto.CategoryRequest;
import com.supermarket.store.grocery.dto.CategoryResponse;
import com.supermarket.store.grocery.entity.Category;
import com.supermarket.store.grocery.repository.CategoryRepository;

@Service
@Transactional
public class CategoryService {

    private final CategoryRepository categories;

    public CategoryService(CategoryRepository categories) {
        this.categories = categories;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> findAll() {
        return categories.findAll().stream().map(CategoryService::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse findById(Long id) {
        return toResponse(getCategory(id));
    }

    public CategoryResponse create(CategoryRequest request) {
        Category category = new Category();
        apply(category, request);
        return toResponse(categories.save(category));
    }

    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = getCategory(id);
        apply(category, request);
        return toResponse(categories.save(category));
    }

    public void delete(Long id) {
        categories.delete(getCategory(id));
    }

    private Category getCategory(Long id) {
        return categories.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category " + id + " was not found"));
    }

    private static void apply(Category category, CategoryRequest request) {
        category.setName(request.name().trim());
        category.setDescription(request.description());
    }

    private static CategoryResponse toResponse(Category category) {
        return new CategoryResponse(category.getId(), category.getName(), category.getDescription());
    }
}
