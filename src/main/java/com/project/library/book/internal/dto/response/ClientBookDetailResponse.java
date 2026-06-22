package com.project.library.book.internal.dto.response;

import java.util.UUID;

public record ClientBookDetailResponse(
        UUID id,
        String title,
        String coverUrl,
        String publisherName,
        long totalQuantity,
        long availableQuantity
) {}