package com.project.library.book.internal.dto.request;

import jakarta.validation.constraints.NotBlank;

public record PublisherRequest(
        @NotBlank(message = "validation.publisher_not_blank")
        String name,
        String description
) {
}
