package com.project.library.book.internal.service;

import com.project.library.book.internal.dto.request.CategoryRequest;
import com.project.library.book.internal.dto.response.AuthorResponse;
import com.project.library.book.internal.dto.response.CategoryResponse;
import com.project.library.book.internal.entity.Category;

import java.util.List;
import java.util.UUID;

public interface CategoryService {
    CategoryResponse createCategory(CategoryRequest categoryRequest);
    List<UUID> resolveCategoryIds(List<UUID> categoryIds);
    List<CategoryResponse> getAllCategories();
    List<CategoryResponse> findCategory(String name);
    CategoryResponse getCategoryById(UUID id);
    List<Category> getByIds(List<UUID> categoryIds);
    void updateCategory(UUID id, CategoryRequest categoryRequest);
    void deleteCategory(UUID id);
}
