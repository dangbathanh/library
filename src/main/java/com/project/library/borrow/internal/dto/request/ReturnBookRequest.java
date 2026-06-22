package com.project.library.borrow.internal.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ReturnBookRequest(
        @NotBlank(message = "Mã barcode không được để trống")
        String barcode,

        @NotNull
        Boolean isDamaged
) {
}
