package com.wheres.api.agenda.infrastructure.presenter;

import com.wheres.api.agenda.application.dto.AgendaEntryResponseDTO;
import com.wheres.api.agenda.domain.entity.AgendaItem;
import com.wheres.api.agenda.domain.model.AgendaItemType;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.domain.repository.EventRepository;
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
    private final EventRepository eventRepository;
    private final StorageGateway storageGateway;

    public AgendaPresenter(PlaceRepository placeRepository, EventRepository eventRepository, StorageGateway storageGateway) {
        this.placeRepository = placeRepository;
        this.eventRepository = eventRepository;
        this.storageGateway = storageGateway;
    }

    public List<AgendaEntryResponseDTO> toAgendaEntryList(
            List<Event> confirmedEvents, List<AgendaItem> customItems, boolean past) {
        return toAgendaEntryList(confirmedEvents, customItems, past, false);
    }

    public List<AgendaEntryResponseDTO> toAgendaEntryList(
            List<Event> confirmedEvents, List<AgendaItem> customItems, boolean past, boolean includeIds) {
        List<AgendaEntryResponseDTO> entries = new ArrayList<>();

        for (Event event : confirmedEvents) {
            entries.add(fromEvent(event, includeIds));
        }
        for (AgendaItem item : customItems) {
            entries.add(fromCustomItem(item, includeIds));
        }

        Comparator<AgendaEntryResponseDTO> byDate = Comparator
                .comparing(AgendaEntryResponseDTO::scheduledDate, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(AgendaEntryResponseDTO::scheduledStartTime, Comparator.nullsLast(Comparator.naturalOrder()));

        entries.sort(past ? byDate.reversed() : byDate);

        return entries;
    }

    private AgendaEntryResponseDTO fromEvent(Event event, boolean includeIds) {
        String photoUrl = null;
        if (event.getPhotoUrl() != null) {
            photoUrl = storageGateway.generateTemporaryAccessUrl(event.getPhotoUrl(), Duration.ofMinutes(5));
        }

        String locationLabel = null;
        if (event.getPlace() != null && event.getPlace().getAddress() != null) {
            locationLabel = event.getPlace().getAddress().getDisplayAddressOrFallback();
        } else if (event.getAddress() != null) {
            locationLabel = event.getAddress().getDisplayAddressOrFallback();
        }

        LocalDate scheduledDate = event.getStartDate() != null ? event.getStartDate().toLocalDate() : null;
        LocalTime scheduledStartTime = event.getStartDate() != null ? event.getStartDate().toLocalTime() : null;

        return new AgendaEntryResponseDTO(
            includeIds ? event.getId() : null,
                "EVENT",
                event.getName(),
                event.getAliasName(),
                photoUrl,
                scheduledDate,
                scheduledStartTime,
                locationLabel,
                null
        );
    }

    private AgendaEntryResponseDTO fromCustomItem(AgendaItem item, boolean includeIds) {
        if (item.getType() == AgendaItemType.PLACE) {
            return fromPlace(item, includeIds);
        }
        if (item.getType() == AgendaItemType.EVENT) {
            return fromEventItem(item, includeIds);
        }
        return fromExternal(item, includeIds);
    }

    private AgendaEntryResponseDTO fromEventItem(AgendaItem item, boolean includeIds) {
        Event event = item.getAliasName() != null
                ? eventRepository.findByAliasName(item.getAliasName()).orElse(null)
                : null;

        String title = event != null ? event.getName() : item.getAliasName();
        String photoUrl = null;
        String locationLabel = null;

        if (event != null) {
            if (event.getPhotoUrl() != null) {
                photoUrl = storageGateway.generateTemporaryAccessUrl(event.getPhotoUrl(), Duration.ofMinutes(5));
            }
            if (event.getPlace() != null && event.getPlace().getAddress() != null) {
                locationLabel = event.getPlace().getAddress().getDisplayAddressOrFallback();
            } else if (event.getAddress() != null) {
                locationLabel = event.getAddress().getDisplayAddressOrFallback();
            }
        }

        return new AgendaEntryResponseDTO(
            includeIds ? item.getId() : null,
                "EVENT",
                title,
                item.getAliasName(),
                photoUrl,
                item.getScheduledDate(),
                item.getScheduledStartTime(),
                locationLabel,
                item.getNotes()
        );
    }

    private AgendaEntryResponseDTO fromPlace(AgendaItem item, boolean includeIds) {
        Place place = placeRepository.findByAliasName(item.getAliasName()).orElse(null);

        String title = place != null ? place.getName() : item.getAliasName();
        String aliasName = item.getAliasName();
        String photoUrl = null;
        String locationLabel = null;

        if (place != null) {
            if (place.getPhotoUrl() != null) {
                photoUrl = storageGateway.generateTemporaryAccessUrl(place.getPhotoUrl(), Duration.ofMinutes(5));
            }
            if (place.getAddress() != null && place.getAddress().getDisplayAddressOrFallback() != null) {
                locationLabel = place.getAddress().getDisplayAddressOrFallback();
            }
        }

        return new AgendaEntryResponseDTO(
            includeIds ? item.getId() : null,
                "PLACE",
                title,
                aliasName,
                photoUrl,
                item.getScheduledDate(),
                item.getScheduledStartTime(),
                locationLabel,
                item.getNotes()
        );
    }

    private AgendaEntryResponseDTO fromExternal(AgendaItem item, boolean includeIds) {
        return new AgendaEntryResponseDTO(
                includeIds ? item.getId() : null,
                "FREE",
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
