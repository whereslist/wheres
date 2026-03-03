package com.wheres.api.feed.domain.model;

import java.math.BigDecimal;

/**
 * Context for the community (geo-proximity) feed.
 * <p>
 * Holds the user's current coordinates and search parameters.
 * Items within {@code radiusKm} whose address is not older than {@code maxAgeDays}
 * are eligible for the community feed.
 * </p>
 *
 * @param latitude   user's current latitude
 * @param longitude  user's current longitude
 * @param radiusKm   search radius in kilometres (e.g. 10–50)
 * @param maxAgeDays only include items created/updated within the last N days
 */
public record CommunityFeedContext(
        BigDecimal latitude,
        BigDecimal longitude,
        double radiusKm,
        int maxAgeDays
) {
    public CommunityFeedContext {
        if (latitude == null || longitude == null)
            throw new IllegalArgumentException("Coordinates are required for community feed");
        if (radiusKm <= 0)
            throw new IllegalArgumentException("Radius must be positive");
        if (maxAgeDays <= 0)
            throw new IllegalArgumentException("Max age must be positive");
    }
}
