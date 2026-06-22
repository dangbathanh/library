package com.project.library.borrow.internal.dto;

import com.project.library.core.constant.BorrowStatus;

import java.time.Instant;
import java.util.UUID;

public interface AdminBorrowRecordProjection {
    UUID getBorrowRecordId();
    UUID getUserId();
    String getBookTitle();
    String getCoverUrl();
    String getBarcode();
    Instant getBorrowedAt();
    Instant getDueDate();
    BorrowStatus getStatus();
}

