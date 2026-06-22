package com.project.library.book.internal.dto.response;

import lombok.Builder;

import java.util.List;

@Builder
public record BookPreviewResponse(
        String googleBookId,
        String isbn,
        String title,
        String description,
        Integer pageCount,
        String printType,
        String language,
        String publishDate,
        String coverUrl,
        List<AuthorResponse> authors,
        PublisherResponse publisher
) {}
