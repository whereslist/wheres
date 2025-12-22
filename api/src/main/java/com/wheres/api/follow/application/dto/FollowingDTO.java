package com.wheres.api.follow.application.dto;

import com.wheres.api.follow.domain.entity.TargetType;

public record FollowingDTO(
        String aliasName,
        String name,
        String photoUrl,
        TargetType type,
        String category
) {
}