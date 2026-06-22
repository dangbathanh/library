package com.project.library.post.internal.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreatePostRequest(
    @NotNull
    UUID bookId,
    @NotBlank
    String content
)  {
}
