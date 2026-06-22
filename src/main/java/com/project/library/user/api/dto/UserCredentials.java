package com.project.library.user.api.dto;

import java.util.Set;
import java.util.UUID;

public record UserCredentials(
        UUID id,
        String username,
        String password,
        Set<String> roles,
        Set<String> permissions
) {
}
