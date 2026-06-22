package com.project.library.user.internal.dto.response;

import java.util.List;

public record PageResponse<T>(
        List<T> records,
        int pageNumber,
        int pageSize,
        long totalElements,
        int totalPages
) {
}
