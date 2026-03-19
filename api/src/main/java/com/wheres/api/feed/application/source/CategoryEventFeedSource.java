package com.wheres.api.feed.application.source;

import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.NeighborhoodFeedContext;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * "Eventos por perto" — category section showing nearby events ordered by date.
 * Wraps the existing {@link NeighborhoodEventFeedSource} as a sectioned source.
 */
@Component
public class CategoryEventFeedSource implements SectionedNeighborhoodFeedSource {

    private final NeighborhoodEventFeedSource delegate;

    public CategoryEventFeedSource(NeighborhoodEventFeedSource delegate) {
        this.delegate = delegate;
    }

    @Override
    public String getSectionKey() {
        return "EVENT";
    }

    @Override
    public int getOrder() {
        return 10;
    }

    @Override
    public List<FeedItem> getItems(NeighborhoodFeedContext context, int limit) {
        return delegate.getItems(context, limit);
    }
}
