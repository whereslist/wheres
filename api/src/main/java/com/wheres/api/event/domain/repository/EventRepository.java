package com.wheres.api.event.domain.repository;

import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.domain.model.EventStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Event domain operations.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
public interface EventRepository {

    /**
     * Saves an event.
     */
    Event save(Event event);

    /**
     * Finds an event by its ID.
     */
    Optional<Event> findById(UUID id);

    /**
     * Finds an event by its alias name.
     */
    Optional<Event> findByAliasName(String aliasName);

    /**
     * Finds an event ID by its alias name.
     */
    Optional<UUID> findIdByAliasName(String aliasName);

    /**
     * Lists all active/upcoming events (not finished or cancelled).
     */
    List<Event> findAllActiveEvents();

    /**
     * Lists events by status.
     */
    List<Event> findByStatus(EventStatus status);

    /**
     * Lists events happening at a specific place.
     */
    List<Event> findByPlaceId(UUID placeId);

    /**
     * Lists events that are scheduled after a given date.
     */
    List<Event> findUpcomingEvents(LocalDateTime afterDate);

    /**
     * Lists events by owner account ID.
     */
    List<Event> findByOwnerAccountId(UUID ownerAccountId);

    /**
     * Deletes an event.
     */
    void delete(Event event);
}
