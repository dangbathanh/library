package com.project.library.core.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    UNAUTHENTICATED(HttpStatus.UNAUTHORIZED, "auth.unauthenticated"),
    UNAUTHORIZED(HttpStatus.FORBIDDEN, "auth.unauthorized"),

    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "user.not_found"),
    ROLE_NOT_FOUND(HttpStatus.NOT_FOUND, "role.not_found"),
    PERMISSION_NOT_FOUND(HttpStatus.NOT_FOUND, "permission.not_found"),
    CATEGORY_NOT_FOUND(HttpStatus.NOT_FOUND, "category.not_found"),
    AUTHOR_NOT_FOUND(HttpStatus.NOT_FOUND, "author.not_found"),
    PUBLISHER_NOT_FOUND(HttpStatus.NOT_FOUND, "publisher.not_found"),
    BOOK_NOT_FOUND(HttpStatus.NOT_FOUND, "book.not_found"),
    BOOK_NOT_AVAILABLE(HttpStatus.BAD_REQUEST, "book.not_available"),
    BORROW_RECORD_NOT_FOUND(HttpStatus.NOT_FOUND, "borrow.not_found"),
    POST_NOT_FOUND(HttpStatus.NOT_FOUND, "post.not_found"),
    COMMENT_NOT_FOUND(HttpStatus.NOT_FOUND, "comment.not_found"),

    USER_EXIST(HttpStatus.CONFLICT, "user.exist"),
    EMAIL_EXIST(HttpStatus.CONFLICT, "user.email_exist"),
    PHONE_NUMBER_EXIST(HttpStatus.CONFLICT, "user.phone_exist"),
    IDENTITY_NUMBER_EXIST(HttpStatus.CONFLICT, "user.identity_number_exist"),
    CATEGORY_EXIST(HttpStatus.CONFLICT, "category.exist"),

    INVALID_BORROW(HttpStatus.BAD_REQUEST, "error.invalid_borrow"),

    STORAGE_UPLOAD_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "error.upload_failed"),

    UNSUPPORTED_MEDIA_TYPE(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "auth.unsupported_media_type"),
    TOKEN_REUSE_DETECTION(HttpStatus.BAD_REQUEST, "auth.token_reuse"),
    INVALID_KEY(HttpStatus.BAD_REQUEST, "validation.invalid_key"),
    INVALID_BODY(HttpStatus.BAD_REQUEST, "error.missing_request_body"),



    UNCATEGORIZED_EXCEPTION(HttpStatus.INTERNAL_SERVER_ERROR, "system.error_unknown"),
    TOKEN_EXPIRED(HttpStatus.BAD_REQUEST, "auth.token_expired" );

    private final HttpStatus httpStatus;
    private final String messageKey;
}
