package com.wheres.api.follow.domain.entity;

import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "followerId"})
public class Follow {
    private UUID id;
    private UUID followerId;
    private TargetType targetType;
    private UUID targetId;
    private Instant createdAt;

    public Follow(UUID id, UUID followerId, TargetType targetType, UUID targetId, Instant createdAt) {
        if (followerId == null) throw new IllegalArgumentException("Follower ID cannot be null");
        if (targetType == null) throw new IllegalArgumentException("Target Type cannot be null");
        if (targetId == null) throw new IllegalArgumentException("Target ID cannot be null");
        this.id = id;
        this.followerId = followerId;
        this.targetType = targetType;
        this.targetId = targetId;
        this.createdAt = createdAt == null ? Instant.now() : createdAt;
    }

}