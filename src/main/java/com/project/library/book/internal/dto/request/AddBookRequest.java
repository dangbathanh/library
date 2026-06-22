package com.project.library.book.internal.dto.request;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public record AddBookRequest(
        String googleBookId,
        String isbn,
        String title,
        String subTitle,
        String description,
        Integer pageCount,
        String printType,
        String language,
        String publishDate,
        String coverUrl,
        MultipartFile coverFile,
        List<BookAuthorRequest> authors,
        BookPublisherRequest publisher,
        List<UUID> categoryIds,
        Integer quantity
) {
    public record BookAuthorRequest(
            String id,
            String name,
            String shortDescription
    ) {}
    public record BookPublisherRequest(
            String id,
            String name
    ) {}
}



