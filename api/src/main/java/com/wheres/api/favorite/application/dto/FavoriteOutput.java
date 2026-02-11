package com.wheres.api.favorite.application.dto;

import com.wheres.api.follow.domain.entity.TargetType;
import java.time.Instant;
import java.util.UUID;

public record FavoriteOutput(
        UUID id,
        UUID followerId,
        TargetType type,
        UUID targetId,
        String aliasName,
        String name,
        String photoUrl,
        Instant createdAt
) {
}
