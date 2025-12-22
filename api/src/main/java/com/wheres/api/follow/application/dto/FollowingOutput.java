package com.wheres.api.follow.application.dto;

import com.wheres.api.follow.domain.entity.TargetType;

public record FollowingOutput(
        String aliasName,
        String name,
        String photoUrl,
        TargetType type,
        Object targetEntity
) {
}
