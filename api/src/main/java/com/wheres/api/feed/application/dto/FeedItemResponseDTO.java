package com.wheres.api.feed.application.dto;

import com.wheres.api.feed.domain.model.FeedItemType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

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
        String currency,
        Float rating,
        String reviewedEntityType,
        LocalDate scheduledDate,
        Long followerCount,
        Long recentEngagement,
        Boolean isLive,
        String evidenceTag,
        String evidenceDetail
) {}
