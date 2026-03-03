package com.wheres.api.feed.application.usecase;

import com.wheres.api.feed.application.source.CommunityFeedSource;
import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.CommunityFeedContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

/**
 * Builds the community (geo-proximity) feed.
 * <p>
 * Collects items from all registered {@link CommunityFeedSource} beans,
 * merges them in memory sorted by {@code createdAt DESC}, and returns the
 * requested page.
 * </p>
 * <p>
 *  "Show me everything public, created in the last X days,
 *   within Y km, ordered by recency."
 * </p>
 */
@Service
public class GetCommunityFeedUseCase {

    private static final double DEFAULT_RADIUS_KM = 25.0;
    private static final int DEFAULT_MAX_AGE_DAYS = 30;

    private final List<CommunityFeedSource> communitySources;

    public GetCommunityFeedUseCase(List<CommunityFeedSource> communitySources) {
        this.communitySources = communitySources;
    }

    public Page<FeedItem> execute(BigDecimal latitude, BigDecimal longitude,
                                  Double radiusKm, Integer maxAgeDays,
                                  int page, int size) {

        double radius = (radiusKm != null && radiusKm > 0) ? radiusKm : DEFAULT_RADIUS_KM;
        int maxAge = (maxAgeDays != null && maxAgeDays > 0) ? maxAgeDays : DEFAULT_MAX_AGE_DAYS;

        CommunityFeedContext context = new CommunityFeedContext(latitude, longitude, radius, maxAge);

        int limit = (page + 1) * size;

        List<FeedItem> merged = communitySources.stream()
                .flatMap(source -> source.getItems(context, limit).stream())
                .filter(item -> item.getCreatedAt() != null)
                .sorted(Comparator.comparing(FeedItem::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();

        int from = page * size;
        if (from >= merged.size()) {
            return Page.empty(PageRequest.of(page, size));
        }
        int to = Math.min(from + size, merged.size());
        return new PageImpl<>(merged.subList(from, to), PageRequest.of(page, size), merged.size());
    }
}
