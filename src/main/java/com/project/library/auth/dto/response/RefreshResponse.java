package com.project.library.auth.dto.response;

public record RefreshResponse(
        String accessToken,
        String refreshToken
) {
}
