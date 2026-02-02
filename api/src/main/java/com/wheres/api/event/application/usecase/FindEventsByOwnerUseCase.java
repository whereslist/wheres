package com.wheres.api.event.application.usecase;

import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.domain.repository.EventRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.UUID;

/**
 * Use case for finding events owned by a specific account.
 */
@Service
@Validated
public class FindEventsByOwnerUseCase {

    private final EventRepository eventRepository;

    public FindEventsByOwnerUseCase(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    public List<Event> execute(UUID ownerAccountId) {
        return eventRepository.findByOwnerAccountId(ownerAccountId);
    }
}
