package com.project.library.post.internal.dto.response;

import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record PostResponse(
        UUID id,
        String content,
        UUID bookId,
        UUID userId,
        Instant createdAt,
        Long likeCount,
        Long commentCount,
        boolean isLiked
) {
}
