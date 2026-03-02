package com.wheres.api.feed.application.dto;

import com.wheres.api.feed.domain.model.FeedItemType;

import java.math.BigDecimal;
import java.time.Instant;

public record FeedItemResponseDTO(
        String slug,
        FeedItemType type,
        String title,
        String subtitle,
        String thumbnailUrl,
        String ownerAliasName,
        String ownerPhotoUrl,
        Instant createdAt,
        BigDecimal price,
        String currency
) {}
