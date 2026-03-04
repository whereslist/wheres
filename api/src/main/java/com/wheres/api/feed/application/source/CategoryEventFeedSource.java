package com.wheres.api.feed.application.source;

import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.CommunityFeedContext;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * "Eventos por perto" — category section showing nearby events ordered by date.
 * Wraps the existing {@link CommunityEventFeedSource} as a sectioned source.
 */
@Component
public class CategoryEventFeedSource implements SectionedCommunityFeedSource {

    private final CommunityEventFeedSource delegate;

    public CategoryEventFeedSource(CommunityEventFeedSource delegate) {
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
    public List<FeedItem> getItems(CommunityFeedContext context, int limit) {
        return delegate.getItems(context, limit);
    }
}
