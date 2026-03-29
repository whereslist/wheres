package com.wheres.api.communitypost.application.dto;

import com.wheres.api.alias.domain.model.AliasType;

import java.time.LocalDateTime;

public record CommunityPostResponseDTO(
        String slug,
        String authorAliasName,
        AliasType authorAliasType,
        String authorPhotoUrl,
        String content,
        boolean pinned,
        long commentCount,
        long reactionCount,
        boolean viewerReacted,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
