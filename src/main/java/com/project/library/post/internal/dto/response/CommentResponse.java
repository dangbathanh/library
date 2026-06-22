package com.project.library.post.internal.dto.response;

import java.time.Instant;
import java.util.UUID;

public record CommentResponse(
        UUID id,
        UUID userId,
        String content,
        Instant createdAt
) {
}
