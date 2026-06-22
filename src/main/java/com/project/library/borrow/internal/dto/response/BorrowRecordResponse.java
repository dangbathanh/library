package com.project.library.borrow.internal.dto.response;

import com.project.library.core.constant.BorrowStatus;

import java.time.Instant;
import java.util.UUID;

public record BorrowRecordResponse(
        UUID id,
        UUID userId,
        UUID bookItemId,
        String bookTitle,
        String barcode,
        BorrowStatus status,
        Instant borrowedAt,
        Instant dueDate
) {
}
