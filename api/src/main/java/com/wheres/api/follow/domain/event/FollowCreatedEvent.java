package com.wheres.api.follow.domain.event;

import com.wheres.api.follow.domain.entity.TargetType;

import java.util.UUID;

public record FollowCreatedEvent(UUID followerId, TargetType targetType, UUID targetId) {
}
