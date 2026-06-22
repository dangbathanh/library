package com.project.library.book.internal.dto.response;

import java.util.UUID;

public record CategoryResponse(
        UUID id,
        String name
) {
}
