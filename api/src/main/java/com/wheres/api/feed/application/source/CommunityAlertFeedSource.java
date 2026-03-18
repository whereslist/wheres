package com.wheres.api.feed.application.source;

import com.wheres.api.communityAlert.domain.entity.CommunityAlert;
import com.wheres.api.communityAlert.infrastructure.mapper.CommunityAlertMapper;
import com.wheres.api.communityAlert.infrastructure.persistence.SpringDataCommunityAlertRepository;
import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.CommunityFeedContext;
import com.wheres.api.feed.domain.model.FeedItemType;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Feed source for community alerts.
 * Appears as section "alerts_nearby" (order = 0 — always first).
 */
@Component
public class CommunityAlertFeedSource implements CommunityFeedSource, SectionedCommunityFeedSource {

    private final SpringDataCommunityAlertRepository repository;
    private final CommunityAlertMapper mapper;

    public CommunityAlertFeedSource(SpringDataCommunityAlertRepository repository,
                                    CommunityAlertMapper mapper) {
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
    public List<FeedItem> getItems(CommunityFeedContext context, int limit) {
        return repository.findNearbyActive(
                        context.latitude().doubleValue(),
                        context.longitude().doubleValue(),
                        context.radiusKm(),
                        limit)
                .stream()
                .map(e -> toFeedItem(mapper.toDomain(e)))
                .toList();
    }

    private FeedItem toFeedItem(CommunityAlert alert) {
        return FeedItem.builder()
                .slug(alert.getSlug())
                .type(FeedItemType.COMMUNITY_ALERT)
                .title(alert.getType() != null ? "alert.type." + alert.getType().name() : "alert.type.SECURITY_ALERT")
                .subtitle(alert.getDescription())
                .thumbnailUrl(alert.getPhotoUrl())
                .createdAt(alert.getCreatedAt())
                .evidenceTag("urgent")
                .isLive(true)
                .build();
    }
}
