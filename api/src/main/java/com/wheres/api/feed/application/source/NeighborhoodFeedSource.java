package com.wheres.api.feed.application.source;

import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.NeighborhoodFeedContext;

import java.util.List;

/**
 * Strategy interface for contributing items to the neighborhood (geo-proximity) feed.
 * <p>
 * Each implementation provides a specific content type (products, services, events, places)
 * filtered by geographic proximity. New content types are added by creating a new
 * {@code @Component} that implements this interface — the {@code GetNeighborhoodFeedUseCase}
 * discovers them automatically via Spring injection (Open/Closed Principle).
 * </p>
 */
public interface NeighborhoodFeedSource {

    /**
     * Returns up to {@code limit} feed items within the geographic radius
     * defined by the given context.
     *
     * @param context geo-proximity parameters (lat, lon, radius, max age)
     * @param limit   maximum number of items to return (used for overfetch pagination)
     * @return ordered list of feed items, most recent first
     */
    List<FeedItem> getItems(NeighborhoodFeedContext context, int limit);
}
