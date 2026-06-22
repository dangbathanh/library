package com.project.library.book.internal.dto.response;

import java.util.List;
import java.util.UUID;

public record AddBookResponse(
        UUID bookId,
        String title,
        List<String> generatedBarcodes
) {

}
