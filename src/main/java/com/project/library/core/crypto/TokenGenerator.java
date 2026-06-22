package com.project.library.core.crypto;

import io.jsonwebtoken.Claims;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public interface TokenGenerator {
    String generateAccessToken(String username, UUID userId, Set<String> roles, Instant now);
    String generateRefreshToken(String username, UUID userId, UUID jti, Instant now);
    Claims parseRefreshToken(String refreshToken);
}
