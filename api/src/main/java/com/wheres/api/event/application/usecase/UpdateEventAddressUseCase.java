package com.wheres.api.event.application.usecase;

import com.wheres.api.address.application.dto.NewAddressDTO;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.address.application.usecase.FindOrCreateAddressUseCase;
import com.wheres.api.event.application.dto.UpdateEventAddressDTO;
import com.wheres.api.event.domain.event.EventSavedEvent;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.domain.repository.EventRepository;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.domain.repository.PlaceRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UpdateEventAddressUseCase {

    private final EventRepository eventRepository;
    private final PlaceRepository placeRepository;
    private final FindOrCreateAddressUseCase findOrCreateAddressUseCase;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public Event execute(String aliasName, UpdateEventAddressDTO dto, UUID accountId) {
        if (dto == null) {
            throw new IllegalArgumentException("Address payload is required");
        }

        Event event = eventRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new EntityNotFoundException("Event not found: " + aliasName));

        // Verify ownership
        if (event.getOwnerAccountId() == null || !event.getOwnerAccountId().equals(accountId)) {
            throw new AccessDeniedException("You are not the organizer of this event");
        }

        boolean placeReferenceProvided = dto.placeId() != null
                || (dto.placeAliasName() != null && !dto.placeAliasName().isEmpty());

        // Try to find place by ID or aliasName
        Optional<Place> placeOpt = Optional.empty();
        if (dto.placeId() != null) {
            placeOpt = placeRepository.findById(dto.placeId());
        } else if (dto.placeAliasName() != null && !dto.placeAliasName().isEmpty()) {
            placeOpt = placeRepository.findByAliasName(dto.placeAliasName());
        }
        if (placeReferenceProvided && placeOpt.isEmpty()) {
            throw new IllegalArgumentException("Selected place was not found");
        }

        if (placeOpt.isPresent()) {
            // Event happens at an existing place
            Place place = placeOpt.get();
            if (place.getEffectiveAddress() == null
                    || place.getEffectiveAddress().getLatitude() == null
                    || place.getEffectiveAddress().getLongitude() == null) {
                throw new IllegalArgumentException("Selected place does not have valid coordinates");
            }
            event.setPlace(place);
            event.setAddress(place.getAddress());
        } else if (dto.address() != null) {
        // Event has a standalone address
        NewAddressDTO addressDTO = dto.address();
        Address savedAddress = findOrCreateAddressUseCase.execute(addressDTO);
        event.setPlace(null);
        event.setAddress(savedAddress);
        } else {
            throw new IllegalArgumentException("Location is required: select a place or provide an address with coordinates");
        }

        Event savedEvent = eventRepository.save(event);
        eventPublisher.publishEvent(new EventSavedEvent(savedEvent));

        return savedEvent;
    }
}
