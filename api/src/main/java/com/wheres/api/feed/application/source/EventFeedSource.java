package com.wheres.api.feed.application.source;

import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.domain.repository.EventRepository;
import com.wheres.api.feed.application.resolver.AliasPhotoResolver;
import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.FeedContext;
import com.wheres.api.feed.domain.model.FeedItemType;
import org.springframework.stereotype.Component;

import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class EventFeedSource implements FeedSource {

    private final EventRepository eventRepository;
    private final AliasPhotoResolver aliasPhotoResolver;

    public EventFeedSource(EventRepository eventRepository,
                           AliasPhotoResolver aliasPhotoResolver) {
        this.eventRepository = eventRepository;
        this.aliasPhotoResolver = aliasPhotoResolver;
    }

    @Override
    public List<FeedItem> getItems(FeedContext context, int limit) {
        List<Event> events = eventRepository
                .findPublishedOrOngoingByAliasNameIn(context.aliasNames(), limit);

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
