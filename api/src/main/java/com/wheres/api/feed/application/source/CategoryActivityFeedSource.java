package com.wheres.api.feed.application.source;

import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.NeighborhoodFeedContext;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * "Activities nearby" — category section showing recurring activities ordered by next occurrence.
 */
@Component
public class CategoryActivityFeedSource implements SectionedNeighborhoodFeedSource {

    private final NeighborhoodActivityFeedSource delegate;

    public CategoryActivityFeedSource(NeighborhoodActivityFeedSource delegate) {
        this.delegate = delegate;
    }

    @Override
    public String getSectionKey() {
        return "ACTIVITY";
    }

    @Override
    public int getOrder() {
        return 5;
    }

    @Override
    public List<FeedItem> getItems(NeighborhoodFeedContext context, int limit) {
        return delegate.getItems(context, limit);
    }
}
