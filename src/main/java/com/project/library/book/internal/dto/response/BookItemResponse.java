package com.project.library.book.internal.dto.response;

public record BookItemResponse(
        String barcode,
        String status
) {}