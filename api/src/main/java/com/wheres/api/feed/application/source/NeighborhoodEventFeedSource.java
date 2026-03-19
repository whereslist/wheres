package com.wheres.api.feed.application.source;

import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.feed.application.resolver.AliasPhotoResolver;
import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.NeighborhoodFeedContext;
import com.wheres.api.feed.domain.model.FeedItemType;
import com.wheres.api.event.infrastructure.persistence.SpringDataEventRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class NeighborhoodEventFeedSource implements NeighborhoodFeedSource {

    private final SpringDataEventRepository eventRepository;
    private final AliasPhotoResolver aliasPhotoResolver;
    private final com.wheres.api.event.infrastructure.mapper.EventMapper eventMapper;

    public NeighborhoodEventFeedSource(SpringDataEventRepository eventRepository,
                                    AliasPhotoResolver aliasPhotoResolver,
                                    com.wheres.api.event.infrastructure.mapper.EventMapper eventMapper) {
        this.eventRepository = eventRepository;
        this.aliasPhotoResolver = aliasPhotoResolver;
        this.eventMapper = eventMapper;
    }

    @Override
    public List<FeedItem> getItems(NeighborhoodFeedContext context, int limit) {
        List<Event> events = eventRepository.findNearbyPublished(
                context.latitude().doubleValue(),
                context.longitude().doubleValue(),
                context.radiusKm(),
                context.maxAgeDays(),
                PageRequest.of(0, limit)).stream()
                .map(eventMapper::toDomain).toList();

        Map<String, AliasType> photoKeys = new HashMap<>();
        events.forEach(e -> photoKeys.put(e.getAliasName(), AliasType.EVENT));
        Map<String, String> photos = aliasPhotoResolver.resolveAll(photoKeys);

        return events.stream()
                .map(e -> toFeedItem(e, photos))
                .toList();
    }

    private FeedItem toFeedItem(Event e, Map<String, String> photos) {
        String ownerPhotoUrl = photos.get(e.getAliasName());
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
