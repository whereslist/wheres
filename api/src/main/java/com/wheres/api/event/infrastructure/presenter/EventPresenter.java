package com.wheres.api.event.infrastructure.presenter;

import com.wheres.api.address.application.dto.AddressResponseDTO;
import com.wheres.api.event.application.dto.EventProfileResponseDTO;
import com.wheres.api.event.application.dto.ScheduleItemResponseDTO;
import com.wheres.api.event.application.dto.ScheduleParticipantDTO;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.domain.entity.ScheduleParticipant;
import com.wheres.api.event.domain.model.EventStatus;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.shared.feature.application.dto.ProfileDTO;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;
import java.util.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.stream.Collectors;

/**
 * Presenter for Event data transformation to DTOs.
 */
@Component
public class EventPresenter {

    private final StorageGateway storageGateway;
    private final PersonRepository personRepository;

    public EventPresenter(StorageGateway storageGateway, PersonRepository personRepository) {
        this.storageGateway = storageGateway;
        this.personRepository = personRepository;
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
        var timezone = resolveTimezone(event);
        LocalDateTime now = timezone != null
                ? LocalDateTime.now(ZoneId.of(timezone))
                : LocalDateTime.now();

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
            timezone,
            computeIsPast(event, now),
            event.isFull(),
            computeIsHappening(event, now),
            isFollowing,
            isConfirmed,
            isFavorite
        );
    }

    public List<ScheduleItemResponseDTO> buildScheduleItemDtos(Event event) {
        if (event.getScheduleItems() == null || event.getScheduleItems().isEmpty()) {
            return Collections.emptyList();
        }

        // Resolve "now" in the event's timezone (fallback to server timezone)
        String tz = resolveTimezone(event);
        ZoneId zoneId = (tz != null) ? ZoneId.of(tz) : ZoneId.systemDefault();
        LocalDateTime nowInEventLocale = LocalDateTime.now(zoneId);

        // Collect all personAliasNames across all participants for batch lookup
        Set<String> aliasNames = event.getScheduleItems().stream()
                .flatMap(item -> item.getParticipants().stream())
                .map(ScheduleParticipant::getPersonAliasName)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // Single batch query to resolve all persons
        Map<String, Person> personMap = aliasNames.isEmpty() ? Collections.emptyMap() :
                personRepository.findAllByAliasNameIn(aliasNames).stream()
                        .collect(Collectors.toMap(Person::getAliasName, p -> p));

        return event.getScheduleItems().stream()
                .map(item -> {
                    List<ScheduleParticipantDTO> participantDtos = item.getParticipants().stream()
                            .map(p -> {
                                if (p.getPersonAliasName() != null) {
                                    Person person = personMap.get(p.getPersonAliasName());
                                    if (person != null) {
                                        String personPhotoUrl = person.getPhotoUrl() != null
                                                ? generateSecurePhotoUrl(person.getPhotoUrl()) : null;
                                        return new ScheduleParticipantDTO(
                                                person.getName(), person.getAliasName(), personPhotoUrl);
                                    }
                                }
                                // Unregistered participant or alias not found — use stored name
                                return new ScheduleParticipantDTO(p.getPersonName(), p.getPersonAliasName(), null);
                            })
                            .toList();

                    boolean isLive = item.getStartDateTime() != null && item.getEndDateTime() != null
                        && !nowInEventLocale.isBefore(item.getStartDateTime()) 
                        && !nowInEventLocale.isAfter(item.getEndDateTime());
                    boolean isPast = item.getEndDateTime() != null 
                        && nowInEventLocale.isAfter(item.getEndDateTime());

                    return new ScheduleItemResponseDTO(
                            item.getName(),
                            item.getDescription(),
                            item.getStartDateTime(),
                            item.getEndDateTime(),
                            item.getOrderIndex(),
                            participantDtos,
                            isLive,
                            isPast
                    );
                })
                .toList();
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

    private boolean computeIsPast(Event event, LocalDateTime now) {
        if (event.getStatus() == EventStatus.FINISHED
                || event.getStatus() == EventStatus.CANCELED) {
            return true;
        }
        return event.getEndDate() != null && now.isAfter(event.getEndDate());
    }

    private boolean computeIsHappening(Event event, LocalDateTime now) {
        if (event.getStatus() == EventStatus.ONGOING) {
            return true;
        }
        if (event.getStartDate() == null) {
            return false;
        }
        if (event.getStatus() == EventStatus.FINISHED
                || event.getStatus() == EventStatus.CANCELED) {
            return false;
        }
        boolean hasStarted = !now.isBefore(event.getStartDate());
        boolean notEnded = event.getEndDate() == null || !now.isAfter(event.getEndDate());
        return hasStarted && notEnded
                && event.getStatus() == EventStatus.PUBLISHED;
    }

    private String resolveTimezone(Event event) {
        var address = event.getAddress();
        if (address == null && event.getPlace() != null) {
            address = event.getPlace().getAddress();
        }
        if (address != null && address.getStreet() != null
                && address.getStreet().getCity() != null
                && address.getStreet().getCity().getTimeZone() != null) {
            return address.getStreet().getCity().getTimeZone().getTimeZone();
        }
        return null;
    }

    private String generateSecurePhotoUrl(String photoPath) {
        return storageGateway.generateTemporaryAccessUrl(
                photoPath,
                Duration.ofMinutes(5)
        );
    }
}
