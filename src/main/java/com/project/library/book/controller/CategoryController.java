package com.project.library.book.controller;

import com.project.library.book.internal.dto.request.CategoryRequest;
import com.project.library.book.internal.dto.response.CategoryResponse;
import com.project.library.book.internal.service.CategoryService;
import com.project.library.core.utils.ApiResponse;
import com.project.library.core.utils.MessageService;
import com.project.library.core.utils.ResponseUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("api/v1/admin/categories")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;
    private final MessageService messageService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getAllCategories() {
        List<CategoryResponse> responses = categoryService.getAllCategories();
        String successMessage = messageService.getMessage("common.get_all_categories_success");
        return ResponseUtil.success(successMessage, responses);
    }

    @PostMapping
    @PreAuthorize("@ss.checkPermission(#httpServletRequest)")
    public ResponseEntity<ApiResponse<CategoryResponse>> create(
            @Valid @RequestBody CategoryRequest categoryRequest,
            HttpServletRequest httpServletRequest
    ){
        CategoryResponse response = categoryService.createCategory(categoryRequest);
        String successMessage = messageService.getMessage("admin.create_category_success");
        return ResponseUtil.success(successMessage, response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("@ss.checkPermission(#httpServletRequest)")
    public ResponseEntity<ApiResponse<Void>> update(
            @PathVariable UUID id,
            @Valid @RequestBody CategoryRequest updateRequest,
            HttpServletRequest httpServletRequest) {

        categoryService.updateCategory(id, updateRequest);
        String successMessage = messageService.getMessage("admin.update_category_success");
        return ResponseUtil.success(successMessage, null);
    }


    @DeleteMapping("/{id}")
    @PreAuthorize("@ss.checkPermission(#httpServletRequest)")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable UUID id,
            HttpServletRequest httpServletRequest) {
        categoryService.deleteCategory(id);
        String successMessage = messageService.getMessage("admin.delete_category_success");
        return ResponseUtil.success(successMessage, null);
    }

}
