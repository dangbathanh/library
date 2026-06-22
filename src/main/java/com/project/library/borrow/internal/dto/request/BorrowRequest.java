package com.project.library.borrow.internal.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record BorrowRequest(
        @NotNull
        UUID userId,
        @NotNull
        String barcode,
        @NotNull
        @Min(value = 1, message = "Số ngày mượn phải là số dương lớn hơn 0")
        @Max(value = 30, message = "Số ngày mượn tối đa là 30 ngày")
        Integer borrowDays
) {
}
