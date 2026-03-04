package com.wheres.api.feed.application.source;

import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.CommunityFeedContext;

import java.util.List;

/**
 * Strategy interface for contributing items to a specific section of the community feed.
 * <p>
 * Unlike {@link CommunityFeedSource} (flat list), each implementation targets one
 * thematic section (e.g., "happening_now", "trending") and enriches items with
 * evidence metadata explaining <em>why</em> each item appears.
 * </p>
 */
public interface SectionedCommunityFeedSource {

    /** Section key used by the frontend (e.g., "happening_now", "new_nearby", "trending", "local_favorites"). */
    String getSectionKey();

    /** Display order — lower values appear first. */
    int getOrder();

    /** Fetch items for this section. */
    List<FeedItem> getItems(CommunityFeedContext context, int limit);
}
