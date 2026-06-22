package com.project.library.borrow.internal.dto.request;

import jakarta.validation.constraints.NotBlank;

public record ConfirmBorrowRequest(
        @NotBlank
        String barcode
) {
}
