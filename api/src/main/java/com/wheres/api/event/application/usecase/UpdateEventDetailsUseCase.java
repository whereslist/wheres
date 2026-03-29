package com.wheres.api.event.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.alias.application.usecase.ValidateAliasUniquenessUseCase;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.domain.repository.AliasRepository;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.event.application.dto.UpdateEventDetailsRequestDTO;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.domain.event.EventSavedEvent;
import com.wheres.api.event.domain.repository.EventRepository;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.serviceProvider.domain.repository.ServiceProviderRepository;
import com.wheres.api.shared.exception.AccessForbiddenException;
import com.wheres.api.shared.exception.RecordNotFoundException;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Use case for updating event details.
 */
@Service
public class UpdateEventDetailsUseCase {

    private final EventRepository eventRepository;
    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final ValidateAliasUniquenessUseCase validateAliasUniquenessUseCase;
    private final ApplicationEventPublisher eventPublisher;
    private final PersonRepository personRepository;
    private final PlaceRepository placeRepository;
    private final AliasRepository aliasRepository;
    private final ServiceProviderRepository serviceProviderRepository;
    private final CommunityRepository communityRepository;

    public UpdateEventDetailsUseCase(
            EventRepository eventRepository,
            GetCurrentAccountUseCase getCurrentAccountUseCase,
            ValidateAliasUniquenessUseCase validateAliasUniquenessUseCase,
            ApplicationEventPublisher eventPublisher,
            PersonRepository personRepository,
            PlaceRepository placeRepository,
            AliasRepository aliasRepository,
            ServiceProviderRepository serviceProviderRepository,
            CommunityRepository communityRepository) {
        this.eventRepository = eventRepository;
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.validateAliasUniquenessUseCase = validateAliasUniquenessUseCase;
        this.eventPublisher = eventPublisher;
        this.personRepository = personRepository;
        this.placeRepository = placeRepository;
        this.aliasRepository = aliasRepository;
        this.serviceProviderRepository = serviceProviderRepository;
        this.communityRepository = communityRepository;
    }

    @Transactional
    public void execute(String eventAliasToUpdate, UpdateEventDetailsRequestDTO dto) {
        var currentUser = getCurrentAccountUseCase.execute();
        Event event = eventRepository.findByAliasName(eventAliasToUpdate)
                .orElseThrow(() -> new RecordNotFoundException(eventAliasToUpdate));

        if (!Objects.equals(event.getOwnerAccountId(), currentUser.getId())) {
            throw new AccessForbiddenException();
        }

        if (dto.name() != null) {
            event.setName(dto.name());
        }

        if (dto.description() != null) {
            event.setDescription(dto.description());
        }

        if (dto.aliasName() != null && !dto.aliasName().equals(event.getAliasName())) {
            validateAliasUniquenessUseCase.execute(dto.aliasName());
            event.setAliasName(dto.aliasName());
        }

        if (dto.startDate() != null) {
            event.setStartDate(dto.startDate());
        }

        if (dto.endDate() != null) {
            event.setEndDate(dto.endDate());
        }

        if (dto.capacity() != null) {
            event.setCapacity(dto.capacity());
        }

        if (dto.externalUrl() != null) {
            event.setExternalUrl(dto.externalUrl());
        }

        if (dto.listedOnProfile() != null) {
            event.setListedOnProfile(dto.listedOnProfile());
        }

        if (dto.ownerAliasName() != null) {
            Alias newAlias = dto.ownerAliasName().isBlank()
                ? personRepository.findByAccountId(currentUser.getId())
                    .map(Person::getAlias)
                    .orElseThrow(() -> new RecordNotFoundException("person for account " + currentUser.getId()))
                : resolveAndValidateAlias(dto.ownerAliasName(), currentUser.getId());
            event.setOwnerAlias(newAlias);
        }

        // Replace schedule if provided
        if (dto.schedule() != null) {
            var schedule = dto.schedule().stream().map(s -> {
                var item = new com.wheres.api.event.domain.entity.ScheduleItem();
                item.setName(s.name());
                item.setDescription(s.description());
                item.setStartDateTime(s.startDateTime());
                item.setEndDateTime(s.endDateTime());
                item.setOrderIndex(s.orderIndex());

                List<com.wheres.api.event.domain.entity.ScheduleParticipant> participants =
                        s.participants() == null ? List.of() :
                        s.participants().stream().map(p ->
                                new com.wheres.api.event.domain.entity.ScheduleParticipant(
                                        p.personAliasName(), p.personName())
                        ).toList();
                item.setParticipants(participants);
                item.setCreatedAt(Instant.now());

                return item;
            }).toList();
            event.setScheduleItems(schedule);
        }

        Event saved = eventRepository.save(event);
        eventPublisher.publishEvent(new EventSavedEvent(saved));
    }

    private Alias resolveAndValidateAlias(String aliasName, UUID accountId) {
        Alias alias = aliasRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new RecordNotFoundException("alias " + aliasName));

        switch (alias.getAliasType()) {
            case PERSON -> {
                Person person = personRepository.findByAccountId(accountId)
                        .orElseThrow(() -> new RecordNotFoundException("person for account " + accountId));
                if (!person.getAliasName().equals(aliasName)) {
                    throw new IllegalArgumentException("Cannot publish as another person's profile");
                }
            }
            case PLACE -> {
                Place place = placeRepository.findByAliasName(aliasName)
                        .orElseThrow(() -> new RecordNotFoundException("place " + aliasName));
                if (!place.getPlaceOwnerAccountId().equals(accountId)) {
                    throw new IllegalArgumentException("Not authorized to publish as this place");
                }
            }
            case EVENT -> throw new IllegalArgumentException("Events cannot be published under an event alias");
            case SERVICE_PROVIDER -> {
                var profProfile = serviceProviderRepository.findByAliasName(aliasName)
                        .orElseThrow(() -> new RecordNotFoundException("service provider profile " + aliasName));
                if (!profProfile.getOwnerAccountId().equals(accountId)) {
                    throw new IllegalArgumentException("Not authorized to publish as this professional profile");
                }
            }
            case COMMUNITY -> {
                var community = communityRepository.findByAliasName(aliasName)
                        .orElseThrow(() -> new RecordNotFoundException("community " + aliasName));
                if (!community.getOwnerAccountId().equals(accountId)) {
                    throw new IllegalArgumentException("Not authorized to publish as this community");
                }
            }
        }
        return alias;
    }
}
