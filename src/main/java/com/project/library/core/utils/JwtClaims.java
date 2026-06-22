package com.project.library.core.utils;

import java.util.Set;
import java.util.UUID;

public record JwtClaims(
        String username,
        Set<String> roles,
        UUID jti
) {
}
