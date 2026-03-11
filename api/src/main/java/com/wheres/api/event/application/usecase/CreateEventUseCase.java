package com.wheres.api.event.application.usecase;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.event.AccountUpdatedEvent;
import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.account.domain.model.Role;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.address.application.usecase.FindOrCreateAddressUseCase;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.alias.application.usecase.CheckAliasAvailabilityUseCase;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.alias.domain.service.AliasGenerator;
import com.wheres.api.event.application.dto.NewEventDTO;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.domain.event.EventSavedEvent;
import com.wheres.api.event.domain.model.EventStatus;
import com.wheres.api.event.domain.repository.EventRepository;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.shared.feature.domain.entity.Profile;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Use case for creating a new event.
 */
@Service
public class CreateEventUseCase {

    private final EventRepository eventRepository;
    private final PlaceRepository placeRepository;
    private final CheckAliasAvailabilityUseCase checkAliasAvailabilityUseCase;
    private final AliasGenerator aliasGenerator;
    private final ApplicationEventPublisher eventPublisher;
    private final AccountGateway accountGateway;
    private final AccountRepository accountRepository;
    private final FindOrCreateAddressUseCase findOrCreateAddressUseCase;

    public CreateEventUseCase(
            EventRepository eventRepository,
            PlaceRepository placeRepository,
            CheckAliasAvailabilityUseCase checkAliasAvailabilityUseCase,
            AliasGenerator aliasGenerator,
            ApplicationEventPublisher eventPublisher,
            AccountGateway accountGateway,
            AccountRepository accountRepository,
            FindOrCreateAddressUseCase findOrCreateAddressUseCase) {
        this.eventRepository = eventRepository;
        this.placeRepository = placeRepository;
        this.checkAliasAvailabilityUseCase = checkAliasAvailabilityUseCase;
        this.aliasGenerator = aliasGenerator;
        this.eventPublisher = eventPublisher;
        this.accountGateway = accountGateway;
        this.accountRepository = accountRepository;
        this.findOrCreateAddressUseCase = findOrCreateAddressUseCase;
    }

    @Transactional
    public Event execute(NewEventDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Event payload is required");
        }

        Account account = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated to create an event"));
        UUID ownerAccountId = account.getId();

        if (dto.startDate() != null && dto.endDate() != null && dto.endDate().isBefore(dto.startDate())) {
            throw new IllegalArgumentException("End date must be after start date");
        }

        String aliasName;
        do {
            aliasName = aliasGenerator.generateFromName(dto.title(), "event");
        } while (!checkAliasAvailabilityUseCase.execute(aliasName));

        var alias = Alias.builder()
                .aliasName(aliasName)
                .aliasType(AliasType.EVENT)
                .build();

        var profile = Profile.builder()
                .name(dto.title())
                .description(dto.description())
                .build();

        boolean placeReferenceProvided = dto.placeId() != null
                || (dto.placeAliasName() != null && !dto.placeAliasName().isBlank());

        // Resolve place by ID or by alias name
        Place place = null;
        if (dto.placeId() != null) {
            place = placeRepository.findById(dto.placeId()).orElse(null);
        } else if (dto.placeAliasName() != null && !dto.placeAliasName().isBlank()) {
            place = placeRepository.findByAliasName(dto.placeAliasName()).orElse(null);
        }
        if (placeReferenceProvided && place == null) {
            throw new IllegalArgumentException("Selected place was not found");
        }

        // Create address from geocoding data if no place was selected.
        Address address = null;
        if (place == null && dto.address() != null) {
            address = findOrCreateAddressUseCase.execute(dto.address());
        }
        if (place == null && address == null) {
            throw new IllegalArgumentException("Location is required: select a place or provide an address with coordinates");
        }
        if (place != null && (place.getEffectiveAddress() == null
                || place.getEffectiveAddress().getLatitude() == null
                || place.getEffectiveAddress().getLongitude() == null)) {
            throw new IllegalArgumentException("Selected place does not have valid coordinates");
        }

        var newEvent = Event.builder()
                .profile(profile)
                .alias(alias)
                .ownerAccountId(ownerAccountId)
                .startDate(dto.startDate())
                .endDate(dto.endDate())
                .eventType(dto.eventType())
                .status(EventStatus.PUBLISHED)
                .capacity(dto.capacity())
                .externalUrl(dto.externalUrl())
                .place(place)
                .address(address)
                .build();

        // Assign EVENT_ORGANIZER role to the user if they don't have it yet
        if (!account.getRoles().contains(Role.ROLE_EVENT_ORGANIZER)) {
            account.addRole(Role.ROLE_EVENT_ORGANIZER);
            Account savedAccount = accountRepository.save(account);
            // Publish event to refresh all user sessions with updated roles
            eventPublisher.publishEvent(new AccountUpdatedEvent(savedAccount));
        }

        Event savedEvent = eventRepository.save(newEvent);
        eventPublisher.publishEvent(new EventSavedEvent(savedEvent));
        return savedEvent;
    }
}
