package com.wheres.api.feed.application.source;

import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.CommunityFeedContext;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * "Serviços por perto" — category section showing nearby services.
 * Wraps the existing {@link CommunityServiceFeedSource} as a sectioned source.
 */
@Component
public class CategoryServiceFeedSource implements SectionedCommunityFeedSource {

    private final CommunityServiceFeedSource delegate;

    public CategoryServiceFeedSource(CommunityServiceFeedSource delegate) {
        this.delegate = delegate;
    }

    @Override
    public String getSectionKey() {
        return "SERVICE";
    }

    @Override
    public int getOrder() {
        return 11;
    }

    @Override
    public List<FeedItem> getItems(CommunityFeedContext context, int limit) {
        return delegate.getItems(context, limit);
    }
}
