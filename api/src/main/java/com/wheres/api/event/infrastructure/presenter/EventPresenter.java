package com.wheres.api.event.infrastructure.presenter;

import com.wheres.api.address.application.dto.AddressResponseDTO;
import com.wheres.api.event.application.dto.EventProfileResponseDTO;
import com.wheres.api.event.application.dto.ScheduleItemResponseDTO;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.shared.feature.application.dto.ProfileDTO;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;
import java.util.List;
import java.time.Duration;
import java.util.stream.Collectors;

/**
 * Presenter for Event data transformation to DTOs.
 */
@Component
public class EventPresenter {

    private final StorageGateway storageGateway;

    public EventPresenter(StorageGateway storageGateway) {
        this.storageGateway = storageGateway;
    }

    public EventProfileResponseDTO toEventProfileResponseDTO(Event event, boolean isFollowing, boolean isConfirmed, boolean isFavorite) {
        if (event == null) {
            return null;
        }

        String photoUrl = event.getPhotoUrl() != null ? event.getPhotoUrl() : null;
        String securePhotoUrl = photoUrl != null ? generateSecurePhotoUrl(photoUrl) : null;

        var profileDto = new ProfileDTO(
                event.getName(),
                event.getDescription(),
                securePhotoUrl
        );

        // Build address response DTO
        var addressDto = buildAddressResponseDTO(event);

        List<ScheduleItemResponseDTO> scheduleDtos = event.getScheduleItems() == null ? java.util.Collections.emptyList() :
            event.getScheduleItems().stream()
                .map(item -> new ScheduleItemResponseDTO(
                    item.getId(),
                    item.getName(),
                    item.getDescription(),
                    item.getStartDateTime(),
                    item.getEndDateTime(),
                    item.getOrderIndex(),
                    item.getPersonAliasName(),
                    item.getPersonName()
                ))
                .collect(Collectors.toList());

        return new EventProfileResponseDTO(
            profileDto,
            event.getAliasName(),
            event.getStartDate(),
            event.getEndDate(),
            event.getEventType(),
            event.getStatus(),
            event.getCapacity(),
            event.getConfirmedCount(),
            event.getExternalUrl(),
            event.getPlaceAliasName(),
            event.getPlaceName(),
            event.getAddressFormatted(),
            addressDto,
            scheduleDtos,
            event.isPastEvent(),
            event.isFull(),
            event.isHappening(),
            isFollowing,
            isConfirmed,
            isFavorite
        );
    }

    private AddressResponseDTO buildAddressResponseDTO(Event event) {
        var address = event.getAddress();
        // fallback to place address when event has a linked place but no own address
        if (address == null && event.getPlace() != null) {
            address = event.getPlace().getAddress();
        }
        if (address == null) {
            return null;
        }

        AddressResponseDTO.CountryDTO countryDto = null;
        if (address.getCountry() != null) {
            var locale = LocaleContextHolder.getLocale();
            countryDto = new AddressResponseDTO.CountryDTO(
                    address.getCountry().getCountryCode(),
                    address.getCountry().getCountryCodeAlpha2(),
                    address.getCountry().getName(locale)
            );
        }

        AddressResponseDTO.RegionDTO regionDto = null;
        // region can be stored directly on address or inferred from street->city->region
        var region = address.getRegion();
        if (region == null && address.getStreet() != null && address.getStreet().getCity() != null) {
            region = address.getStreet().getCity().getRegion();
        }
        if (region != null) {
            var locale = LocaleContextHolder.getLocale();
            regionDto = new AddressResponseDTO.RegionDTO(
                    region.getRegionShortCode(),
                    region.getName(locale)
            );
        }

        return new AddressResponseDTO(
                address.getId(),
                address.getFormattedAddress(),
                address.getLatitude(),
                address.getLongitude(),
                address.getNumber(),
                address.getUnitNumber(),
                countryDto,
                regionDto
        );
    }

    private String generateSecurePhotoUrl(String photoPath) {
        return storageGateway.generateTemporaryAccessUrl(
                photoPath,
                Duration.ofMinutes(5)
        );
    }
}
