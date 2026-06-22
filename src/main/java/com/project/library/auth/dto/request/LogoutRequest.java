package com.project.library.auth.dto.request;

public record LogoutRequest(
        String refreshToken
) {
}
