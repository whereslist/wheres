package com.wheres.api.message.application.dto;

import java.time.Instant;
import java.util.UUID;

public record MessageResponseDTO(
        UUID id,
        String authorAliasName,
        String authorPhotoUrl,
        String content,
        Instant createdAt
) {}
