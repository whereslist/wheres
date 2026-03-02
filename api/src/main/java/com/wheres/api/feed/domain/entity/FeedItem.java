package com.wheres.api.feed.domain.entity;

import com.wheres.api.feed.domain.model.FeedItemType;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * A unified item that can appear in the social feed.
 * Represents a product, service or event from a followed/favorited alias.
 */
@Getter
@Builder
public class FeedItem {

    /** Navigation slug (product/service slug or event alias name). */
    private final String slug;

    private final FeedItemType type;

    /** Display title. */
    private final String title;

    /**
     * Short contextual line shown below the title.
     * Products/services: formatted price. Events: formatted start date.
     */
    private final String subtitle;

    private final String thumbnailUrl;

    /** The alias that published/organised this item. */
    private final String ownerAliasName;

    /** Unsigned storage path to the owner's profile photo (null if none). */
    private final String ownerPhotoUrl;

    /**
     * Used for chronological ordering across mixed content types.
     * Products/services: createdAt. Events: startDate converted to Instant.
     */
    private final Instant createdAt;

    private final BigDecimal price;
    private final String currency;
}
