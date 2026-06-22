package com.project.library.book.internal.dto.response;

import java.util.UUID;

public record AuthorResponse(
        UUID id,
        String name,
        String shortDescription
) {
}
