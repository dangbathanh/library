package com.project.library.book.internal.dto.response;

import lombok.Builder;

import java.util.UUID;

@Builder
public record PublisherResponse(
        UUID id,
        String name,
        String description
) {}
