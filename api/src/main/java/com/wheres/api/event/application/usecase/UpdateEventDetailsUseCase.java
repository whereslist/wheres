package com.wheres.api.event.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.alias.application.usecase.ValidateAliasUniquenessUseCase;
import com.wheres.api.event.application.dto.UpdateEventDetailsRequestDTO;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.domain.event.EventSavedEvent;
import com.wheres.api.event.domain.repository.EventRepository;
import com.wheres.api.shared.exception.AccessForbiddenException;
import com.wheres.api.shared.exception.RecordNotFoundException;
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

    public UpdateEventDetailsUseCase(
            EventRepository eventRepository,
            GetCurrentAccountUseCase getCurrentAccountUseCase,
            ValidateAliasUniquenessUseCase validateAliasUniquenessUseCase,
            ApplicationEventPublisher eventPublisher) {
        this.eventRepository = eventRepository;
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.validateAliasUniquenessUseCase = validateAliasUniquenessUseCase;
        this.eventPublisher = eventPublisher;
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
}
