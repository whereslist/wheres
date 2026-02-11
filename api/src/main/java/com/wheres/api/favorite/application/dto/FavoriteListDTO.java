package com.wheres.api.favorite.application.dto;

import com.wheres.api.follow.domain.entity.TargetType;
import java.time.Instant;

public record FavoriteListDTO(
        TargetType type,
        String aliasName,
        String name,
        String photoUrl,
        Instant createdAt
) {
}
