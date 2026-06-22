package com.project.library.core.exception;

import lombok.Getter;

@Getter
public class ExcelImportException extends RuntimeException {
    private final byte[] errorFileBytes;

    public ExcelImportException(String message, byte[] errorFileBytes) {
        super(message);
        this.errorFileBytes = errorFileBytes;
    }
}