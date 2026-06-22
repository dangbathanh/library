package com.project.library.auth.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "validation.username_not_blank")
        @Size(min = 4, max = 50, message = "validation.username_size_mismatch")
        @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "validation.username_pattern_mismatch")
        String username,
        @NotBlank(message = "validation.password_not_blank")
        @Size(min = 6, message = "validation.password_size_mismatch")
        String password
) {
}
