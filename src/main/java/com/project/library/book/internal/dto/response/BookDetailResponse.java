package com.project.library.book.internal.dto.response;

import java.util.List;
import java.util.UUID;

public record BookDetailResponse(
        UUID id,
        String title,
        String coverPath,
        String publisherName,
        List<BookItemResponse> bookItems
) {}