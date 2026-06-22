package com.project.library.core.exception;

import com.project.library.core.utils.ApiResponse;
import com.project.library.core.utils.MessageService;
import com.project.library.core.utils.ResponseUtil;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.SignatureException;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;


import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Base64;
import java.util.Map;


@RestControllerAdvice
@RequiredArgsConstructor
@Slf4j
public class GlobalExceptionHandler {
    private final MessageService messageService;

    @ExceptionHandler(AppException.class)
    public ResponseEntity<ApiResponse<Object>> handleAppException(AppException ex) {
        ErrorCode errorCode = ex.getErrorCode();
        String message = messageService.getMessage(errorCode.getMessageKey());

        return ResponseUtil.error(errorCode.getHttpStatus(), errorCode.name(), message);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handleValidation(MethodArgumentNotValidException ex) {
        var fieldError = ex.getBindingResult().getFieldError();
        String key = (fieldError != null) ? fieldError.getDefaultMessage() : "validation.invalid_data";
        String message = messageService.getMessage(key);

        return ResponseUtil.error(HttpStatus.BAD_REQUEST, "INVALID_INPUT", message);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiResponse<Object>> handleHttpMediaTypeNotSupported(HttpMediaTypeNotSupportedException ex) {
        String message = messageService.getMessage("error.unsupported_media_type");

        return ResponseUtil.error(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "UNSUPPORTED_MEDIA_TYPE", message);
    }


    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Object>> handleConstraintViolation(ConstraintViolationException ex) {
        String key = ex.getConstraintViolations().iterator().next().getMessage();
        String message = messageService.getMessage(key);

        return ResponseUtil.error(HttpStatus.BAD_REQUEST, "INVALID_INPUT", message);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Object>> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        String message = messageService.getMessage("system.error_malformed_json");
        return ResponseUtil.error(HttpStatus.BAD_REQUEST, "MALFORMED_JSON", message);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Object>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String message = messageService.getMessage("system.error_type_mismatch", ex.getName());
        return ResponseUtil.error(HttpStatus.BAD_REQUEST, "TYPE_MISMATCH", message);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Object>> handleAccessDenied(AccessDeniedException ex) {
        String message = messageService.getMessage("auth.access_denied");
        return ResponseUtil.error(HttpStatus.FORBIDDEN, "FORBIDDEN", message);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Object>> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        return ResponseUtil.error(HttpStatus.METHOD_NOT_ALLOWED, "METHOD_NOT_ALLOWED", ex.getMessage());
    }

    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<ApiResponse<Object>> handleExpiredJwt(ExpiredJwtException ex) {
        String message = messageService.getMessage("auth.token_expired");
        return ResponseUtil.error(HttpStatus.UNAUTHORIZED, "TOKEN_EXPIRED", message);
    }

    @ExceptionHandler({
            MalformedJwtException.class,
            SignatureException.class,
            UnsupportedJwtException.class
    })
    public ResponseEntity<ApiResponse<Object>> handleInvalidJwt(Exception ex) {
        String message = messageService.getMessage("auth.token_invalid");
        return ResponseUtil.error(HttpStatus.UNAUTHORIZED, "INVALID_TOKEN", message);
    }

    @ExceptionHandler(ExcelImportException.class)
    public ResponseEntity<ApiResponse<Object>> handleExcelImport(ExcelImportException ex) {
        String message = messageService.getMessage("system.excel_error");
        String base64File = Base64.getEncoder().encodeToString(ex.getErrorFileBytes());
        return ResponseUtil.error(
                HttpStatus.BAD_REQUEST,
                message,
                base64File
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleGenericException(Exception ex) {

        log.error("Unhandled Exception: ", ex);

        String message = messageService.getMessage("system.error_unknown");
        return ResponseUtil.error(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_SERVER_ERROR", message);
    }

}
