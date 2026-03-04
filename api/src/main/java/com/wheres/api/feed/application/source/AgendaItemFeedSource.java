package com.wheres.api.feed.application.source;

import com.wheres.api.agenda.domain.entity.AgendaItem;
import com.wheres.api.agenda.domain.repository.AgendaItemRepository;
import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.FeedContext;
import com.wheres.api.feed.domain.model.FeedItemType;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.place.domain.repository.PlaceRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class AgendaItemFeedSource implements FeedSource {

    private final AgendaItemRepository agendaItemRepository;
    private final PersonRepository personRepository;
    private final PlaceRepository placeRepository;

    public AgendaItemFeedSource(AgendaItemRepository agendaItemRepository,
                                PersonRepository personRepository,
                                PlaceRepository placeRepository) {
        this.agendaItemRepository = agendaItemRepository;
        this.personRepository = personRepository;
        this.placeRepository = placeRepository;
    }

    @Override
    public List<FeedItem> getItems(FeedContext context, int limit) {
        if (context.isEmpty()) return List.of();

        List<AgendaItem> items = agendaItemRepository.findByPersonAliasNames(context.aliasNames(), limit);
        if (items.isEmpty()) return List.of();

        Set<UUID> accountIds = items.stream().map(AgendaItem::getAccountId).collect(Collectors.toSet());
        Map<UUID, Person> actorMap = personRepository.findAllByAccountIdIn(accountIds).stream()
                .collect(Collectors.toMap(Person::getAccountId, p -> p));

        // Batch fetch place data (name + photo) instead of N individual findByAliasName calls
        Set<String> placeSlugs = items.stream()
                .map(AgendaItem::getLinkedPlaceAliasName)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<String, String[]> placeData = placeRepository.findNameAndPhotoByAliasNameIn(placeSlugs);

        return items.stream()
                .map(item -> toFeedItem(item, actorMap, placeData))
                .filter(Objects::nonNull)
                .toList();
    }

    private FeedItem toFeedItem(AgendaItem item, Map<UUID, Person> actorMap, Map<String, String[]> placeData) {
        Person actor = actorMap.get(item.getAccountId());
        if (actor == null || item.getLinkedPlaceAliasName() == null) return null;

        String[] data = placeData.get(item.getLinkedPlaceAliasName());
        String title = data != null ? data[0] : item.getLinkedPlaceAliasName();
        String thumbnailUrl = data != null ? data[1] : null;

        return FeedItem.builder()
                .slug(item.getLinkedPlaceAliasName())
                .type(FeedItemType.AGENDA_ITEM)
                .title(title)
                .subtitle(null)
                .thumbnailUrl(thumbnailUrl)
                .ownerAliasName(actor.getAliasName())
                .ownerPhotoUrl(actor.getPhotoUrl())
                .createdAt(item.getCreatedAt())
                .scheduledDate(item.getScheduledDate())
                .build();
    }
}
