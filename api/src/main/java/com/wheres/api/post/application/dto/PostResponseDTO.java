package com.wheres.api.post.application.dto;

import com.wheres.api.address.application.dto.AddressResponseDTO;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.post.domain.model.AudienceType;
import com.wheres.api.post.domain.model.PostStatus;

import java.time.LocalDateTime;
import java.util.List;

public record PostResponseDTO(
        String slug,
        String ownerAliasName,
        AliasType ownerAliasType,
        String ownerPhotoUrl,
        String content,
        AudienceType audienceType,
        PostStatus status,
        String placeAliasName,
        String placeName,
        String addressFormatted,
        AddressResponseDTO address,
        List<String> photoUrls,
        List<String> mentionedAliasNames,
        long viewCount,
        long commentCount,
        long reactionCount,
        boolean likedByMe,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
