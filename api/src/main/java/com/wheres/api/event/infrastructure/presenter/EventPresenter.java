package com.wheres.api.event.infrastructure.presenter;

import com.wheres.api.address.application.dto.AddressResponseDTO;
import com.wheres.api.event.application.dto.EventProfileResponseDTO;
import com.wheres.api.event.application.dto.ScheduleItemResponseDTO;
import com.wheres.api.event.application.dto.ScheduleParticipantDTO;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.domain.entity.ScheduleItem;
import com.wheres.api.event.domain.entity.ScheduleParticipant;
import com.wheres.api.event.domain.model.EventStatus;
import com.wheres.api.event.domain.model.VinculationMode;
import com.wheres.api.event.domain.repository.EventRepository;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.follow.domain.entity.TargetType;
import com.wheres.api.follow.domain.repository.FollowRepository;
import com.wheres.api.shared.feature.application.dto.ProfileDTO;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import com.wheres.api.event.application.dto.EventSummaryDTO;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Presenter for Event data transformation to DTOs.
 */
@Component
public class EventPresenter {

    private final StorageGateway storageGateway;
    private final PersonRepository personRepository;
    private final EventRepository eventRepository;
    private final FollowRepository followRepository;

    public EventPresenter(
            StorageGateway storageGateway,
            PersonRepository personRepository,
            EventRepository eventRepository,
            FollowRepository followRepository) {
        this.storageGateway = storageGateway;
        this.personRepository = personRepository;
        this.eventRepository = eventRepository;
        this.followRepository = followRepository;
    }

    public EventProfileResponseDTO toEventProfileResponseDTO(
            Event event, boolean isFollowing, boolean isConfirmed, boolean isFavorite) {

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

        var addressDto = buildAddressResponseDTO(event);
        var timezone = resolveTimezone(event);
        LocalDateTime now = timezone != null
                ? LocalDateTime.now(ZoneId.of(timezone))
                : LocalDateTime.now();

        // ── Resolve parent event name ─────────────────────────────────────────
        String parentName = null;
        if (event.getParentAliasName() != null) {
            parentName = eventRepository.findByAliasName(event.getParentAliasName())
                    .map(Event::getName)
                    .orElse(null);
        }

        // ── Build featured participants (unique, max 5) ───────────────────────
        List<ScheduleParticipantDTO> featuredParticipants = buildFeaturedParticipants(event);

        long followersCount = followRepository.countFollowers(TargetType.EVENT, event.getId());

        return new EventProfileResponseDTO(
            profileDto,
            event.getAliasName(),
            event.getAbout(),
            event.getOwnerAliasName(),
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
            isFavorite,
            followersCount,
            event.isListedOnProfile(),
            // Hierarchy fields
            event.getParentAliasName(),
            parentName,
            event.getVinculationMode() != null ? event.getVinculationMode() : VinculationMode.OPEN,
            event.isParentApproved(),
            // Featured participants
            featuredParticipants
        );
    }

    /**
     * Builds the list of schedule item DTOs for a given event.
     *
     * <p>For items that link to a child event ({@code childEventAliasName != null}),
     * this method batch-resolves all referenced child events in a single query and
     * enriches each item with the child event's name, photo and address. The
     * {@code isLive}/{@code isPast} flags respect the child event's own timezone.</p>
     *
     * <p>Items whose {@code childEventAliasName} is set but whose child event is not
     * found (deleted or not yet approved) are rendered as plain text items —
     * graceful degradation without breaking the parent's timeline.</p>
     */
    public List<ScheduleItemResponseDTO> buildScheduleItemDtos(Event event) {
        if (event.getScheduleItems() == null || event.getScheduleItems().isEmpty()) {
            return Collections.emptyList();
        }

        // ── 1. Resolve parent event timezone (fallback to server TZ) ─────────
        String parentTz = resolveTimezone(event);
        ZoneId parentZoneId = (parentTz != null) ? ZoneId.of(parentTz) : ZoneId.systemDefault();
        LocalDateTime nowInParentLocale = LocalDateTime.now(parentZoneId);

        // ── 2. Batch-load persons for schedule participants ───────────────────
        Set<String> personAliasNames = event.getScheduleItems().stream()
                .flatMap(item -> item.getParticipants().stream())
                .map(ScheduleParticipant::getPersonAliasName)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<String, Person> personMap = personAliasNames.isEmpty()
                ? Collections.emptyMap()
                : personRepository.findAllByAliasNameIn(personAliasNames).stream()
                        .collect(Collectors.toMap(Person::getAliasName, p -> p));

        // ── 3. Batch-load child events referenced in schedule items ──────────
        Set<String> childAliasNames = event.getScheduleItems().stream()
                .map(ScheduleItem::getChildEventAliasName)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<String, Event> childEventMap = childAliasNames.isEmpty()
                ? Collections.emptyMap()
                : eventRepository.findAllByAliasNameIn(childAliasNames).stream()
                        .collect(Collectors.toMap(Event::getAliasName, e -> e));

        // ── 4. Build DTOs ─────────────────────────────────────────────────────
        return event.getScheduleItems().stream()
                .map(item -> buildScheduleItemDto(item, personMap, childEventMap, nowInParentLocale))
                .toList();
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private ScheduleItemResponseDTO buildScheduleItemDto(
            ScheduleItem item,
            Map<String, Person> personMap,
            Map<String, Event> childEventMap,
            LocalDateTime nowInParentLocale) {

        // Resolve participants
        List<ScheduleParticipantDTO> participantDtos = item.getParticipants().stream()
                .map(p -> resolveParticipant(p, personMap))
                .toList();

        // Resolve child event (if any)
        Event childEvent = item.getChildEventAliasName() != null
                ? childEventMap.get(item.getChildEventAliasName())
                : null;

        // Determine the "now" to use for isLive/isPast:
        // child event items use the child event's timezone so that a sub-event
        // in a different city is displayed correctly in the parent's timeline.
        LocalDateTime nowForItem = nowInParentLocale;
        if (childEvent != null) {
            String childTz = resolveTimezone(childEvent);
            if (childTz != null) {
                nowForItem = LocalDateTime.now(ZoneId.of(childTz));
            }
        }

        boolean isLive = item.getStartDateTime() != null && item.getEndDateTime() != null
                && !nowForItem.isBefore(item.getStartDateTime())
                && !nowForItem.isAfter(item.getEndDateTime());
        boolean isPast = item.getEndDateTime() != null
                && nowForItem.isAfter(item.getEndDateTime());

        // Child event enrichment fields
        String childEventName = null;
        String childEventPhotoUrl = null;
        AddressResponseDTO childLocation = null;

        if (childEvent != null) {
            childEventName = childEvent.getName();
            if (childEvent.getPhotoUrl() != null) {
                childEventPhotoUrl = generateSecurePhotoUrl(childEvent.getPhotoUrl());
            }
            childLocation = buildAddressResponseDTO(childEvent);
        }

        return new ScheduleItemResponseDTO(
                item.getName(),
                item.getDescription(),
                item.getStartDateTime(),
                item.getEndDateTime(),
                item.getOrderIndex(),
                participantDtos,
                isLive,
                isPast,
                // Hierarchy fields — null when item is a plain text entry
                item.getChildEventAliasName(),
                childEventName,
                childEventPhotoUrl,
                // Location fields
                item.getLocationName(),
                childLocation
        );
    }

    private ScheduleParticipantDTO resolveParticipant(ScheduleParticipant p, Map<String, Person> personMap) {
        if (p.getPersonAliasName() != null) {
            Person person = personMap.get(p.getPersonAliasName());
            if (person != null) {
                String personPhotoUrl = person.getPhotoUrl() != null
                        ? generateSecurePhotoUrl(person.getPhotoUrl()) : null;
                return new ScheduleParticipantDTO(person.getName(), person.getAliasName(), personPhotoUrl);
            }
        }
        // Unregistered participant or alias not found — use stored name
        return new ScheduleParticipantDTO(p.getPersonName(), p.getPersonAliasName(), null);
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
                address.getDisplayAddressOrFallback(),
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
        return hasStarted && notEnded && event.getStatus() == EventStatus.PUBLISHED;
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

    /**
     * Collects up to 5 unique participants from all schedule items of an event
     * and returns them as resolved DTOs (with photo URLs when available).
     * Used to render avatar circles on the profile face without a schedule fetch.
     */
    private List<ScheduleParticipantDTO> buildFeaturedParticipants(Event event) {
        if (event.getScheduleItems() == null || event.getScheduleItems().isEmpty()) {
            return Collections.emptyList();
        }

        // Collect unique alias names across all schedule items
        Set<String> aliasNames = event.getScheduleItems().stream()
                .flatMap(item -> item.getParticipants().stream())
                .map(ScheduleParticipant::getPersonAliasName)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        Map<String, Person> personMap = aliasNames.isEmpty()
                ? Collections.emptyMap()
                : personRepository.findAllByAliasNameIn(aliasNames).stream()
                        .collect(Collectors.toMap(Person::getAliasName, p -> p));

        // Walk items in order, deduplicate by alias name (or display name), cap at 5
        Set<String> seen = new LinkedHashSet<>();
        List<ScheduleParticipantDTO> result = new ArrayList<>();

        outer:
        for (ScheduleItem item : event.getScheduleItems()) {
            for (ScheduleParticipant p : item.getParticipants()) {
                String key = p.getPersonAliasName() != null ? p.getPersonAliasName() : p.getPersonName();
                if (key != null && seen.add(key)) {
                    result.add(resolveParticipant(p, personMap));
                    if (result.size() >= 5) break outer;
                }
            }
        }
        return result;
    }

    private String generateSecurePhotoUrl(String photoPath) {
        return storageGateway.generateTemporaryAccessUrl(photoPath, Duration.ofMinutes(5));
    }

    /**
     * Lightweight mapping used for list endpoints (summaries).
     */
    public EventSummaryDTO toEventSummaryDTO(Event event) {
        if (event == null) return null;

        String photoUrl = event.getPhotoUrl() != null ? generateSecurePhotoUrl(event.getPhotoUrl()) : null;

        var timezone = resolveTimezone(event);
        LocalDateTime now = timezone != null ? LocalDateTime.now(ZoneId.of(timezone)) : LocalDateTime.now();

        boolean isPast = computeIsPast(event, now);

        return new EventSummaryDTO(
                event.getAliasName(),
                event.getName(),
                photoUrl,
                event.getStartDate(),
                event.getEndDate(),
                event.getEventType(),
                event.getStatus(),
                event.getPlaceAliasName(),
                event.getPlaceName(),
                event.getAddressFormatted(),
                isPast,
                event.isFull(),
                event.getConfirmedCount()
        );
    }
}
