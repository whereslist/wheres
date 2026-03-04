package com.wheres.api.feed.application.source;

import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.CommunityFeedContext;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * "Produtos por perto" — category section showing nearby products.
 * Wraps the existing {@link CommunityProductFeedSource} as a sectioned source.
 */
@Component
public class CategoryProductFeedSource implements SectionedCommunityFeedSource {

    private final CommunityProductFeedSource delegate;

    public CategoryProductFeedSource(CommunityProductFeedSource delegate) {
        this.delegate = delegate;
    }

    @Override
    public String getSectionKey() {
        return "PRODUCT";
    }

    @Override
    public int getOrder() {
        return 12;
    }

    @Override
    public List<FeedItem> getItems(CommunityFeedContext context, int limit) {
        return delegate.getItems(context, limit);
    }
}
