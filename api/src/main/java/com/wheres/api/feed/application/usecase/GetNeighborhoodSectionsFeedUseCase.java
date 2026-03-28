package com.wheres.api.feed.application.usecase;

import com.wheres.api.feed.application.dto.NeighborhoodSectionDTO;
import com.wheres.api.feed.application.dto.NeighborhoodSectionsResponseDTO;
import com.wheres.api.feed.application.dto.FeedItemResponseDTO;
import com.wheres.api.feed.application.source.SectionedNeighborhoodFeedSource;
import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.NeighborhoodFeedContext;
import com.wheres.api.feed.domain.model.FeedItemType;
import com.wheres.api.feed.infrastructure.presenter.FeedPresenter;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Builds the sectioned neighborhood feed ("mural vivo da vizinhança").
 * <p>
 * Collects items from all {@link SectionedNeighborhoodFeedSource} beans,
 * elects the best hero card, deduplicates it from sections, and returns
 * a {@link NeighborhoodSectionsResponseDTO}.
 * </p>
 */
@Service
public class GetNeighborhoodSectionsFeedUseCase {

    private static final double DEFAULT_RADIUS_KM = 25.0;
    private static final int DEFAULT_MAX_AGE_DAYS = 30;
    private static final int ITEMS_PER_SECTION = 10;

    private final List<SectionedNeighborhoodFeedSource> sectionedSources;
    private final FeedPresenter feedPresenter;

    public GetNeighborhoodSectionsFeedUseCase(List<SectionedNeighborhoodFeedSource> sectionedSources,
                                           FeedPresenter feedPresenter) {
        this.sectionedSources = sectionedSources;
        this.feedPresenter = feedPresenter;
    }

    public NeighborhoodSectionsResponseDTO execute(BigDecimal latitude, BigDecimal longitude,
                                                 Double radiusKm, Integer maxAgeDays) {

        double radius = (radiusKm != null && radiusKm > 0) ? radiusKm : DEFAULT_RADIUS_KM;
        int maxAge = (maxAgeDays != null && maxAgeDays > 0) ? maxAgeDays : DEFAULT_MAX_AGE_DAYS;

        NeighborhoodFeedContext context = new NeighborhoodFeedContext(latitude, longitude, radius, maxAge);

        // Collect all items from all sections for hero election
        List<FeedItem> allItems = sectionedSources.stream()
                .flatMap(source -> source.getItems(context, ITEMS_PER_SECTION).stream())
                .toList();

        // Elect hero: best composite score — alerts are never heroes
        FeedItem heroItem = allItems.stream()
                .filter(item -> item.getType() != FeedItemType.NEIGHBORHOOD_ALERT)
                .max(Comparator.comparingDouble(this::heroScore))
                .orElse(null);

        FeedItemResponseDTO hero = heroItem != null ? feedPresenter.toResponseDTO(heroItem) : null;

        // Build sections in order, excluding hero
        Set<String> heroSlugs = new HashSet<>();
        if (heroItem != null) {
            heroSlugs.add(heroKey(heroItem));
        }

        List<NeighborhoodSectionDTO> sections = sectionedSources.stream()
                .sorted(Comparator.comparingInt(SectionedNeighborhoodFeedSource::getOrder))
                .map(source -> {
                    List<FeedItemResponseDTO> items = source.getItems(context, ITEMS_PER_SECTION).stream()
                            .filter(item -> !heroSlugs.contains(heroKey(item)))
                            .map(feedPresenter::toResponseDTO)
                            .toList();
                    return new NeighborhoodSectionDTO(source.getSectionKey(), items);
                })
                .filter(section -> !section.items().isEmpty())
                .toList();

        return new NeighborhoodSectionsResponseDTO(hero, sections);
    }

    /**
     * Hero score — higher wins.
     * <ul>
     *   <li>40 pts if live (happening now / open)</li>
     *   <li>30 pts if fresh (&lt; 24 h)</li>
     *   <li>engagement × 2 (capped at 20)</li>
     *   <li>(rating / 5) × 10</li>
     * </ul>
     */
    private double heroScore(FeedItem item) {
        double score = 0;
        if (Boolean.TRUE.equals(item.getIsLive())) score += 40;
        if (item.getCreatedAt() != null) {
            long hoursAgo = java.time.Duration.between(item.getCreatedAt(), java.time.Instant.now()).toHours();
            if (hoursAgo < 24) score += 30;
        }
        if (item.getRecentEngagement() != null) {
            score += Math.min(item.getRecentEngagement() * 2, 20);
        }
        if (item.getRating() != null) {
            score += (item.getRating() / 5.0) * 10;
        }
        if (item.getFollowerCount() != null) {
            score += Math.min(Math.log1p(item.getFollowerCount()), 5);
        }
        // Boost items with thumbnails (more visual as hero)
        if (item.getThumbnailUrl() != null) score += 5;
        return score;
    }

    private String heroKey(FeedItem item) {
        return item.getType() + ":" + item.getSlug();
    }
}
