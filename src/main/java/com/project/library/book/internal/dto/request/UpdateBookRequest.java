package com.project.library.book.internal.dto.request;

import java.util.List;
import java.util.UUID;

public record UpdateBookRequest(
        String title,
        String publisherName,
        List<String> authors,
        List<UUID> categoryIds
) {}
