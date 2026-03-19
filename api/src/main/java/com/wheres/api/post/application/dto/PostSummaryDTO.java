package com.wheres.api.post.application.dto;

import com.wheres.api.post.domain.model.AudienceType;

import java.time.LocalDateTime;

public record PostSummaryDTO(
        String slug,
        String ownerAliasName,
        String ownerPhotoUrl,
        String contentPreview,
        String photoUrl,
        AudienceType audienceType,
        long commentCount,
        long reactionCount,
        LocalDateTime createdAt
) {}
