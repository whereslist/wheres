package com.wheres.api.favorite.application.dto;

import com.wheres.api.follow.domain.entity.TargetType;
import java.time.Instant;
import java.util.UUID;

public record FavoriteDTO(
        UUID id,
        TargetType type,
        UUID targetId,
        Instant createdAt
) {
}
