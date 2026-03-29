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
import com.wheres.api.alias.domain.repository.AliasRepository;
import com.wheres.api.alias.domain.service.AliasGenerator;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.event.application.dto.NewEventDTO;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.domain.event.EventSavedEvent;
import com.wheres.api.event.domain.model.EventStatus;
import com.wheres.api.event.domain.repository.EventRepository;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.serviceProvider.domain.repository.ServiceProviderRepository;
import com.wheres.api.shared.feature.domain.entity.Profile;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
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
    private final PersonRepository personRepository;
    private final AliasRepository aliasRepository;
    private final ServiceProviderRepository serviceProviderRepository;
    private final CommunityRepository communityRepository;

    public CreateEventUseCase(
            EventRepository eventRepository,
            PlaceRepository placeRepository,
            CheckAliasAvailabilityUseCase checkAliasAvailabilityUseCase,
            AliasGenerator aliasGenerator,
            ApplicationEventPublisher eventPublisher,
            AccountGateway accountGateway,
            AccountRepository accountRepository,
            FindOrCreateAddressUseCase findOrCreateAddressUseCase,
            PersonRepository personRepository,
            AliasRepository aliasRepository,
            ServiceProviderRepository serviceProviderRepository,
            CommunityRepository communityRepository) {
        this.eventRepository = eventRepository;
        this.placeRepository = placeRepository;
        this.checkAliasAvailabilityUseCase = checkAliasAvailabilityUseCase;
        this.aliasGenerator = aliasGenerator;
        this.eventPublisher = eventPublisher;
        this.accountGateway = accountGateway;
        this.accountRepository = accountRepository;
        this.findOrCreateAddressUseCase = findOrCreateAddressUseCase;
        this.personRepository = personRepository;
        this.aliasRepository = aliasRepository;
        this.serviceProviderRepository = serviceProviderRepository;
        this.communityRepository = communityRepository;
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

        Alias ownerAlias = resolveOwnerAlias(dto.ownerAliasName(), ownerAccountId);

        var newEvent = Event.builder()
                .profile(profile)
                .alias(alias)
                .ownerAlias(ownerAlias)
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

    private Alias resolveOwnerAlias(String requestedAliasName, UUID accountId) {
        if (requestedAliasName == null || requestedAliasName.isBlank()) {
            return personRepository.findByAccountId(accountId)
                    .map(Person::getAlias)
                    .orElseThrow(() -> new RecordNotFoundException("person for account " + accountId));
        }

        Alias alias = aliasRepository.findByAliasName(requestedAliasName)
                .orElseThrow(() -> new RecordNotFoundException("alias " + requestedAliasName));

        switch (alias.getAliasType()) {
            case PERSON -> {
                Person person = personRepository.findByAccountId(accountId)
                        .orElseThrow(() -> new RecordNotFoundException("person for account " + accountId));
                if (!Objects.equals(person.getAliasName(), requestedAliasName)) {
                    throw new IllegalArgumentException("Cannot publish as another person's profile");
                }
            }
            case PLACE -> {
                Place place = placeRepository.findByAliasName(requestedAliasName)
                        .orElseThrow(() -> new RecordNotFoundException("place " + requestedAliasName));
                if (!Objects.equals(place.getPlaceOwnerAccountId(), accountId)) {
                    throw new IllegalArgumentException("Not authorized to publish as this place");
                }
            }
            case EVENT -> throw new IllegalArgumentException("Events cannot be published under an event alias");
            case SERVICE_PROVIDER -> {
                var profile = serviceProviderRepository.findByAliasName(requestedAliasName)
                        .orElseThrow(() -> new RecordNotFoundException("service provider profile " + requestedAliasName));
                if (!Objects.equals(profile.getOwnerAccountId(), accountId)) {
                    throw new IllegalArgumentException("Not authorized to publish as this professional profile");
                }
            }
            case COMMUNITY -> {
                var community = communityRepository.findByAliasName(requestedAliasName)
                        .orElseThrow(() -> new RecordNotFoundException("community " + requestedAliasName));
                if (!Objects.equals(community.getOwnerAccountId(), accountId)) {
                    throw new IllegalArgumentException("Not authorized to publish as this community");
                }
            }
        }

        return alias;
    }
}
