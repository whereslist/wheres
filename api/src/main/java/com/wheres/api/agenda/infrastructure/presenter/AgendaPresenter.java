package com.wheres.api.agenda.infrastructure.presenter;

import com.wheres.api.agenda.application.dto.AgendaEntryResponseDTO;
import com.wheres.api.agenda.domain.entity.AgendaItem;
import com.wheres.api.agenda.domain.model.AgendaItemType;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Component
public class AgendaPresenter {

    private final PlaceRepository placeRepository;
    private final StorageGateway storageGateway;

    public AgendaPresenter(PlaceRepository placeRepository, StorageGateway storageGateway) {
        this.placeRepository = placeRepository;
        this.storageGateway = storageGateway;
    }

    public List<AgendaEntryResponseDTO> toAgendaEntryList(
            List<Event> confirmedEvents, List<AgendaItem> customItems, boolean past) {
        List<AgendaEntryResponseDTO> entries = new ArrayList<>();

        for (Event event : confirmedEvents) {
            entries.add(fromEvent(event));
        }
        for (AgendaItem item : customItems) {
            entries.add(fromCustomItem(item));
        }

        Comparator<AgendaEntryResponseDTO> byDate = Comparator
                .comparing(AgendaEntryResponseDTO::scheduledDate, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(AgendaEntryResponseDTO::scheduledStartTime, Comparator.nullsLast(Comparator.naturalOrder()));

        entries.sort(past ? byDate.reversed() : byDate);

        return entries;
    }

    private AgendaEntryResponseDTO fromEvent(Event event) {
        String photoUrl = event.getPhotoUrl() != null
                ? storageGateway.generateTemporaryAccessUrl(event.getPhotoUrl(), Duration.ofMinutes(5))
                : null;

        LocalDate scheduledDate = event.getStartDate() != null ? event.getStartDate().toLocalDate() : null;
        LocalTime scheduledStartTime = event.getStartDate() != null ? event.getStartDate().toLocalTime() : null;

        String locationLabel = event.getPlaceName() != null ? event.getPlaceName() : event.getAddressFormatted();

        return new AgendaEntryResponseDTO(
                null,
                "CONFIRMED_EVENT",
                event.getName(),
                event.getAliasName(),
                photoUrl,
                scheduledDate,
                scheduledStartTime,
                locationLabel,
                null
        );
    }

    private AgendaEntryResponseDTO fromCustomItem(AgendaItem item) {
        if (item.getType() == AgendaItemType.PLATFORM_PLACE) {
            return fromPlatformPlace(item);
        }
        return fromExternal(item);
    }

    private AgendaEntryResponseDTO fromPlatformPlace(AgendaItem item) {
        Place place = placeRepository.findByAliasName(item.getLinkedPlaceAliasName()).orElse(null);

        String title = place != null ? place.getName() : item.getLinkedPlaceAliasName();
        String aliasName = item.getLinkedPlaceAliasName();
        String photoUrl = null;
        String locationLabel = null;

        if (place != null) {
            if (place.getPhotoUrl() != null) {
                photoUrl = storageGateway.generateTemporaryAccessUrl(place.getPhotoUrl(), Duration.ofMinutes(5));
            }
            if (place.getAddress() != null && place.getAddress().getFormattedAddress() != null) {
                locationLabel = place.getAddress().getFormattedAddress();
            }
        }

        return new AgendaEntryResponseDTO(
                item.getId(),
                "PLATFORM_PLACE",
                title,
                aliasName,
                photoUrl,
                item.getScheduledDate(),
                item.getScheduledStartTime(),
                locationLabel,
                item.getNotes()
        );
    }

    private AgendaEntryResponseDTO fromExternal(AgendaItem item) {
        return new AgendaEntryResponseDTO(
                item.getId(),
                "EXTERNAL",
                item.getTitle(),
                null,
                null,
                item.getScheduledDate(),
                item.getScheduledStartTime(),
                item.getLocationName(),
                item.getNotes()
        );
    }
}
