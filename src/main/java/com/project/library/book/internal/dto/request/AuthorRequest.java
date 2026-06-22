package com.project.library.book.internal.dto.request;

import jakarta.validation.constraints.NotBlank;

public record AuthorRequest(
        @NotBlank(message = "validation.author_not_blank")
        String name,
        String shortDescription,
        String bio
) {
    public AuthorRequest{
        name = (name != null) ? name.trim() : null;
    }
}
