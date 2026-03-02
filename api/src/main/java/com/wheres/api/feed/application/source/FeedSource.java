package com.wheres.api.feed.application.source;

import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.FeedContext;

import java.util.List;

/**
 * Strategy interface for contributing items to the social feed.
 * <p>
 * Each implementation provides a specific content type (products, services, events, …).
 * New content types are added by creating a new {@code @Component} that implements this
 * interface — the {@code GetFeedUseCase} discovers them automatically via Spring injection,
 * keeping it closed for modification (Open/Closed Principle).
 * </p>
 */
public interface FeedSource {

    /**
     * Returns up to {@code limit} feed items relevant to the given context.
     *
     * @param context information about the current user's social graph (followed/favorited aliases)
     * @param limit   maximum number of items to return (used for overfetch pagination)
     * @return ordered list of feed items, most relevant first
     */
    List<FeedItem> getItems(FeedContext context, int limit);
}
