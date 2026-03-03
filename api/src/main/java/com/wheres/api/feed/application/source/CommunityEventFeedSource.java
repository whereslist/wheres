package com.wheres.api.feed.application.source;

import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.feed.application.resolver.AliasPhotoResolver;
import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.CommunityFeedContext;
import com.wheres.api.feed.domain.model.FeedItemType;
import com.wheres.api.event.infrastructure.persistence.SpringDataEventRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.time.ZoneOffset;
import java.util.List;

@Component
public class CommunityEventFeedSource implements CommunityFeedSource {

    private final SpringDataEventRepository eventRepository;
    private final AliasPhotoResolver aliasPhotoResolver;
    private final com.wheres.api.event.infrastructure.mapper.EventMapper eventMapper;

    public CommunityEventFeedSource(SpringDataEventRepository eventRepository,
                                    AliasPhotoResolver aliasPhotoResolver,
                                    com.wheres.api.event.infrastructure.mapper.EventMapper eventMapper) {
        this.eventRepository = eventRepository;
        this.aliasPhotoResolver = aliasPhotoResolver;
        this.eventMapper = eventMapper;
    }

    @Override
    public List<FeedItem> getItems(CommunityFeedContext context, int limit) {
        var entities = eventRepository.findNearbyPublished(
                context.latitude().doubleValue(),
                context.longitude().doubleValue(),
                context.radiusKm(),
                context.maxAgeDays(),
                PageRequest.of(0, limit));
        return entities.stream()
                .map(eventMapper::toDomain)
                .map(this::toFeedItem)
                .toList();
    }

    private FeedItem toFeedItem(Event e) {
        String ownerPhotoUrl = aliasPhotoResolver.resolve(e.getAliasName(), AliasType.EVENT).orElse(null);
        return FeedItem.builder()
                .slug(e.getAliasName())
                .type(FeedItemType.EVENT)
                .title(e.getName())
                .subtitle(e.getStartDate() != null ? e.getStartDate().toString() : null)
                .thumbnailUrl(e.getPhotoUrl())
                .ownerAliasName(e.getAliasName())
                .ownerPhotoUrl(ownerPhotoUrl)
                .createdAt(e.getStartDate() != null
                        ? e.getStartDate().toInstant(ZoneOffset.UTC)
                        : null)
                .price(null)
                .currency(null)
                .build();
    }
}
