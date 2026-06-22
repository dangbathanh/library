package com.project.library.post.internal.dto.request;

import jakarta.validation.constraints.NotBlank;

public record UpdatePostRequest(
        @NotBlank
        String content
) {
}
