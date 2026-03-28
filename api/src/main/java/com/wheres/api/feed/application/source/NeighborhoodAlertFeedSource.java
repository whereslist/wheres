package com.wheres.api.feed.application.source;

import com.wheres.api.neighborhoodAlert.domain.entity.NeighborhoodAlert;
import com.wheres.api.neighborhoodAlert.infrastructure.mapper.NeighborhoodAlertMapper;
import com.wheres.api.neighborhoodAlert.infrastructure.persistence.SpringDataNeighborhoodAlertRepository;
import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.NeighborhoodFeedContext;
import com.wheres.api.feed.domain.model.FeedItemType;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Feed source for neighborhood alerts.
 * Appears as section "alerts_nearby" (order = 0 — always first).
 */
@Component
public class NeighborhoodAlertFeedSource implements NeighborhoodFeedSource, SectionedNeighborhoodFeedSource {

    private final SpringDataNeighborhoodAlertRepository repository;
    private final NeighborhoodAlertMapper mapper;

    public NeighborhoodAlertFeedSource(SpringDataNeighborhoodAlertRepository repository,
                                    NeighborhoodAlertMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public String getSectionKey() {
        return "alerts_nearby";
    }

    @Override
    public int getOrder() {
        return 0; // Always first
    }

    @Override
    public List<FeedItem> getItems(NeighborhoodFeedContext context, int limit) {
        return repository.findNearbyActive(
                        context.latitude().doubleValue(),
                        context.longitude().doubleValue(),
                        context.radiusKm(),
                        limit)
                .stream()
                .map(e -> toFeedItem(mapper.toDomain(e)))
                .toList();
    }

    private FeedItem toFeedItem(NeighborhoodAlert alert) {
        return FeedItem.builder()
                .slug(alert.getSlug())
                .type(FeedItemType.NEIGHBORHOOD_ALERT)
                .title(alert.getType() != null ? "alert.type." + alert.getType().name() : "alert.type.SECURITY_ALERT")
                .subtitle(alert.getDescription())
                .thumbnailUrl(alert.getPhotoUrl())
                .createdAt(alert.getCreatedAt())
                .evidenceTag("urgent")
                .isLive(true)
                .build();
    }
}
