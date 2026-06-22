package com.project.library.book.internal.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotBlank(message = "validation.category_not_blank")
        @Size(max = 100, message = "validation.category_size_mismatch")
        String name
) {
    public CategoryRequest{
        name = (name != null) ? name.trim() : null;
    }
}
