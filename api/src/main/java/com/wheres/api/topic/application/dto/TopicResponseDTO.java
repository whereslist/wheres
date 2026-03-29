package com.wheres.api.topic.application.dto;

import java.time.Instant;

public record TopicResponseDTO(
        String slug,
        String title,
        String authorAliasName,
        String authorPhotoUrl,
        boolean pinned,
        long messageCount,
        Instant lastActivityAt,
        Instant createdAt
) {}
