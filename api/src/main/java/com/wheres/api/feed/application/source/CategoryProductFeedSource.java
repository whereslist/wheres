package com.wheres.api.feed.application.source;

import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.NeighborhoodFeedContext;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * "Produtos por perto" — category section showing nearby products.
 * Wraps the existing {@link NeighborhoodProductFeedSource} as a sectioned source.
 */
@Component
public class CategoryProductFeedSource implements SectionedNeighborhoodFeedSource {

    private final NeighborhoodProductFeedSource delegate;

    public CategoryProductFeedSource(NeighborhoodProductFeedSource delegate) {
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
    public List<FeedItem> getItems(NeighborhoodFeedContext context, int limit) {
        return delegate.getItems(context, limit);
    }
}
