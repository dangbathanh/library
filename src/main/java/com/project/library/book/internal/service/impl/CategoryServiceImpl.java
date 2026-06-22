package com.project.library.book.internal.service.impl;

import com.project.library.book.internal.dto.request.CategoryRequest;
import com.project.library.book.internal.dto.response.AuthorResponse;
import com.project.library.book.internal.dto.response.CategoryResponse;
import com.project.library.book.internal.entity.Author;
import com.project.library.book.internal.entity.Category;
import com.project.library.book.internal.repository.CategoryRepository;
import com.project.library.book.internal.service.CategoryService;
import com.project.library.core.constant.SystemConstants;
import com.project.library.core.exception.AppException;
import com.project.library.core.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {
    private final CategoryRepository categoryRepository;

    @Override
    public CategoryResponse createCategory(CategoryRequest categoryRequest) {
        if(categoryRepository.existsByName(categoryRequest.name())){
            throw new AppException(ErrorCode.CATEGORY_EXIST);
        }
        Category category = Category.builder()
                .name(categoryRequest.name())
                .build();
        Category save = categoryRepository.save(category);
        return new CategoryResponse(save.getId(), save.getName());
    }

    @Override
    @Transactional(readOnly = true)
    public List<UUID> resolveCategoryIds(List<UUID> categoryIds) {
        if (categoryIds == null || categoryIds.isEmpty()) {
            return List.of(SystemConstants.SeedData.UNKNOWN_ID);
        }

        Set<UUID> uniqueIds = new HashSet<>(categoryIds);

        long count = categoryRepository.countByIdIn(uniqueIds);
        if (count != uniqueIds.size()) {
            throw new AppException(ErrorCode.CATEGORY_NOT_FOUND);
        }

        return categoryIds;
    }

    @Override
    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(category -> new CategoryResponse(category.getId(), category.getName()))
                .toList();
    }

    @Override
    public List<CategoryResponse> findCategory(String name) {
        List<Category> categories = categoryRepository.searchByName(name, Limit.of(5));

        return categories.stream()
                .map(category -> new CategoryResponse(
                        category.getId(),
                        category.getName()
                ))
                .toList();
    }

    @Override
    public CategoryResponse getCategoryById(UUID id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));
        return new CategoryResponse(category.getId(), category.getName());
    }

    @Override
    public List<Category> getByIds(List<UUID> categoryIds) {
        if (categoryIds == null || categoryIds.isEmpty()) {
            return Collections.emptyList();
        }
        return categoryRepository.findAllById(categoryIds);
    }

    @Override
    public void updateCategory(UUID id, CategoryRequest categoryRequest) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));
        String newName = categoryRequest.name();

        if (categoryRepository.existsByNameAndIdNot(newName, id)) {
            throw new AppException(ErrorCode.CATEGORY_EXIST);
        }
        category.setName(newName);
        categoryRepository.save(category);
    }

    @Override
    public void deleteCategory(UUID id) {
        if (!categoryRepository.existsById(id)) {
            throw new AppException(ErrorCode.CATEGORY_NOT_FOUND);
        }
            categoryRepository.deleteById(id);
    }
}
