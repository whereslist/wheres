package com.wheres.api.event.application.usecase;

import com.wheres.api.event.application.dto.EventParticipantDTO;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.domain.repository.EventRepository;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Returns the public profile of every confirmed attendee for an event.
 *
 * <p>Confirmed participants are stored as account IDs on the {@link Event} entity.
 * This use case batch-resolves those IDs through the {@link PersonRepository}
 * and returns lightweight DTOs suitable for rendering avatar lists.</p>
 */
@Service
public class GetEventParticipantsUseCase {

    private final EventRepository eventRepository;
    private final PersonRepository personRepository;
    private final StorageGateway storageGateway;

    public GetEventParticipantsUseCase(
            EventRepository eventRepository,
            PersonRepository personRepository,
            StorageGateway storageGateway) {
        this.eventRepository = eventRepository;
        this.personRepository = personRepository;
        this.storageGateway = storageGateway;
    }

    public List<EventParticipantDTO> execute(String aliasName) {
        Event event = eventRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new RecordNotFoundException(aliasName));

        Set<UUID> accountIds = event.getConfirmedParticipantsIds();
        if (accountIds == null || accountIds.isEmpty()) {
            return List.of();
        }

        return personRepository.findAllByAccountIdIn(accountIds).stream()
                .map(this::toDto)
                .toList();
    }

    private EventParticipantDTO toDto(Person person) {
        String photoUrl = person.getPhotoUrl() != null
                ? storageGateway.generateTemporaryAccessUrl(person.getPhotoUrl(), Duration.ofMinutes(5))
                : null;
        return new EventParticipantDTO(person.getName(), person.getAliasName(), photoUrl);
    }
}
