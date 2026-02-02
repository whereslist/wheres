package com.wheres.api.place.application.usecase;

import com.wheres.api.address.application.dto.NewAddressDTO;
import com.wheres.api.address.domain.model.Address;
import com.wheres.api.address.domain.repository.AddressRepository;
import com.wheres.api.place.application.event.PlaceSavedEvent;
import com.wheres.api.place.domain.model.Place;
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
    private final AddressRepository addressRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public Place execute(String aliasName, NewAddressDTO addressDTO, UUID accountId) {
        Place place = placeRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new EntityNotFoundException("Place not found: " + aliasName));

        // Verify ownership
        if (place.getOwner() == null || !place.getOwner().getAccount().getId().equals(accountId)) {
            throw new AccessDeniedException("You are not the owner of this place");
        }

        // Create new address from DTO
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

        // Update place with new address
        place.setAddress(savedAddress);

        Place savedPlace = placeRepository.save(place);
        eventPublisher.publishEvent(new PlaceSavedEvent(savedPlace));

        return savedPlace;
    }
}
