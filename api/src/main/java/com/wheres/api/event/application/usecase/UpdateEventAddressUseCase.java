package com.wheres.api.event.application.usecase;

import com.wheres.api.address.application.dto.NewAddressDTO;
import com.wheres.api.address.domain.model.Address;
import com.wheres.api.address.domain.repository.AddressRepository;
import com.wheres.api.event.application.dto.UpdateEventAddressDTO;
import com.wheres.api.event.application.event.EventSavedEvent;
import com.wheres.api.event.domain.model.Event;
import com.wheres.api.event.domain.repository.EventRepository;
import com.wheres.api.place.domain.model.Place;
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
    private final AddressRepository addressRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public Event execute(String aliasName, UpdateEventAddressDTO dto, UUID accountId) {
        Event event = eventRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new EntityNotFoundException("Event not found: " + aliasName));

        // Verify ownership
        if (event.getOrganizer() == null || !event.getOrganizer().getAccount().getId().equals(accountId)) {
            throw new AccessDeniedException("You are not the organizer of this event");
        }

        // Try to find place by ID or aliasName
        Optional<Place> placeOpt = Optional.empty();
        if (dto.placeId() != null) {
            placeOpt = placeRepository.findById(dto.placeId());
        } else if (dto.placeAliasName() != null && !dto.placeAliasName().isEmpty()) {
            placeOpt = placeRepository.findByAliasName(dto.placeAliasName());
        }

        if (placeOpt.isPresent()) {
            // Event happens at an existing place
            Place place = placeOpt.get();
            event.setPlace(place);
            event.setAddress(place.getAddress());
        } else if (dto.address() != null) {
            // Event has a standalone address
            NewAddressDTO addressDTO = dto.address();
            Address newAddress = Address.builder()
                    .formatted(addressDTO.formattedAddress())
                    .country(addressDTO.countryCode())
                    .state(addressDTO.regionCode())
                    .city(addressDTO.cityName())
                    .neighborhood(addressDTO.neighborhoodName())
                    .street(addressDTO.streetName())
                    .number(addressDTO.number())
                    .complement(addressDTO.unitNumber())
                    .postalCode(addressDTO.postalCode())
                    .latitude(addressDTO.latitude())
                    .longitude(addressDTO.longitude())
                    .build();

            Address savedAddress = addressRepository.save(newAddress);
            event.setPlace(null);
            event.setAddress(savedAddress);
        }

        Event savedEvent = eventRepository.save(event);
        eventPublisher.publishEvent(new EventSavedEvent(savedEvent));

        return savedEvent;
    }
}
