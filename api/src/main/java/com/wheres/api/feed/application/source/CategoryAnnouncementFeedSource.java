package com.wheres.api.feed.application.source;

import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.NeighborhoodFeedContext;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * "Anúncios por perto" — category section showing nearby announcements.
 * Wraps the existing {@link NeighborhoodAnnouncementFeedSource} as a sectioned source.
 */
@Component
public class CategoryAnnouncementFeedSource implements SectionedNeighborhoodFeedSource {

    private final NeighborhoodAnnouncementFeedSource delegate;

    public CategoryAnnouncementFeedSource(NeighborhoodAnnouncementFeedSource delegate) {
        this.delegate = delegate;
    }

    @Override
    public String getSectionKey() {
        return "ANNOUNCEMENT";
    }

    @Override
    public int getOrder() {
        return 13;
    }

    @Override
    public List<FeedItem> getItems(NeighborhoodFeedContext context, int limit) {
        return delegate.getItems(context, limit);
    }
}
