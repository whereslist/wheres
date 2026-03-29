package com.wheres.api.communitypost.application.dto;

import com.wheres.api.alias.domain.model.AliasType;

import java.time.LocalDateTime;
import java.util.UUID;

public record CommunityCommentResponseDTO(
        UUID id,
        String ownerAliasName,
        AliasType ownerAliasType,
        String ownerPhotoUrl,
        String content,
        LocalDateTime createdAt
) {
}
