package com.project.library.auth.dto.response;

public record LoginResponse(
    String accessToken,
    String refreshToken
) {
}
