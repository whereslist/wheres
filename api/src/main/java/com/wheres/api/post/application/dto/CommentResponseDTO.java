package com.wheres.api.post.application.dto;

import com.wheres.api.alias.domain.model.AliasType;

import java.time.LocalDateTime;

public record CommentResponseDTO(
        String id,
        String ownerAliasName,
        AliasType ownerAliasType,
        String ownerPhotoUrl,
        String content,
        LocalDateTime createdAt
) {}
