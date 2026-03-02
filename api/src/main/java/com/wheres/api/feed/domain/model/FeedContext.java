package com.wheres.api.feed.domain.model;

import java.util.Set;
import java.util.UUID;

/**
 * Contextual data needed to build the feed for a given account.
 * Contains the union of all alias names the user follows or has favorited.
 */
public record FeedContext(UUID accountId, Set<String> aliasNames) {

    public boolean isEmpty() {
        return aliasNames == null || aliasNames.isEmpty();
    }
}
