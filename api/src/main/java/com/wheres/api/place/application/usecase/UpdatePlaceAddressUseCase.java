package com.wheres.api.place.application.usecase;

import com.wheres.api.address.application.dto.NewAddressDTO;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.address.application.usecase.FindOrCreateAddressUseCase;
import com.wheres.api.place.domain.event.PlaceSavedEvent;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.domain.repository.PlaceRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UpdatePlaceAddressUseCase {

    private final PlaceRepository placeRepository;
    private final FindOrCreateAddressUseCase findOrCreateAddressUseCase;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public Place execute(String aliasName, NewAddressDTO addressDTO, UUID accountId) {
        if (addressDTO == null) {
            throw new IllegalArgumentException("Address payload is required");
        }

        Place place = placeRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new EntityNotFoundException("Place not found: " + aliasName));

        // Verify ownership
        if (place.getPlaceOwner() == null || place.getPlaceOwner().getAccount() == null || !place.getPlaceOwner().getAccount().getId().equals(accountId)) {
            throw new AccessDeniedException("You are not the owner of this place");
        }

        // Create or find address from DTO
        Address savedAddress = findOrCreateAddressUseCase.execute(addressDTO);

        // Update place with new address
        place.setAddress(savedAddress);

        Place savedPlace = placeRepository.save(place);
        eventPublisher.publishEvent(new PlaceSavedEvent(savedPlace));

        return savedPlace;
    }
}
