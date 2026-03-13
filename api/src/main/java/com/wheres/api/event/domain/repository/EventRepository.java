package com.wheres.api.event.domain.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.wheres.api.event.application.dto.EventListingFilter;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.domain.model.EventStatus;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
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
     * Page-enabled variant to list events by owner account id.
     */
    Page<Event> findByOwnerAccountId(java.util.UUID ownerAccountId, Pageable pageable);

    /**
     * List events that are listed/public for a given owner alias (place or person alias fallback).
     */
    Page<Event> findListedByOwnerAliasName(String ownerAliasName, Pageable pageable);
    Page<Event> findListedByOwnerAliasName(String ownerAliasName, Pageable pageable, EventListingFilter filter);

    /**
     * Finds multiple events by their alias names in a single batch query.
     * Used by the presenter to resolve child-event links in schedule items.
     *
     * @param aliasNames collection of alias names to look up (may be empty)
     * @return list of found events (subset of requested aliases)
     */
    List<Event> findAllByAliasNameIn(Collection<String> aliasNames);

    /**
     * Finds all approved child events that declared the given alias as their parent.
     * Returns only events where {@code parentApproved = true}.
     *
     * @param parentAliasName alias name of the parent event
     * @return approved child events ordered by start date
     */
    List<Event> findApprovedChildEvents(String parentAliasName);

    /**
     * Finds all events where the given account ID is a confirmed participant,
     * ordered by start date ascending.
     */
    List<Event> findByParticipantAccountId(UUID accountId);

    /**
     * Finds upcoming confirmed events (startDate >= cutoff) for a participant, ASC.
     */
    List<Event> findUpcomingByParticipantAccountId(UUID accountId, LocalDateTime cutoff);

    /**
     * Finds past confirmed events (startDate < cutoff) for a participant, DESC.
     */
    List<Event> findPastByParticipantAccountId(UUID accountId, LocalDateTime cutoff);

    Optional<String> findAliasNameById(UUID id);

    Optional<String> findPhotoUrlByAliasName(String aliasName);

    /** Batch-resolve photo URLs for multiple alias names in a single query. */
    java.util.Map<String, String> findPhotoUrlsByAliasNameIn(java.util.Collection<String> aliasNames);

    List<Event> findPublishedOrOngoingByAliasNameIn(Set<String> aliasNames, int limit);

    /**
     * Deletes an event.
     */
    void delete(Event event);
}
