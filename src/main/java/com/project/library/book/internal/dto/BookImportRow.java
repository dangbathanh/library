package com.project.library.book.internal.dto;

import lombok.Builder;

@Builder
public record BookImportRow(
        int rowIndex,
        String isbn,
        String title,
        String coverUrl,
        int pageCount,
        String printType,
        String language,
        String publishDate,
        String description,
        String publisherName,
        String authorsRaw,
        String categoriesRaw,
        int quantity,
        String errorMessage
) {
    public boolean hasError() {
        return errorMessage != null && !errorMessage.isBlank();
    }
}
