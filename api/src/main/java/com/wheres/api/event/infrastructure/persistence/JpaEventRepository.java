package com.wheres.api.event.infrastructure.persistence;

import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.domain.model.EventStatus;
import com.wheres.api.event.domain.repository.EventRepository;
import com.wheres.api.event.infrastructure.mapper.EventMapper;
import com.wheres.api.event.application.dto.EventListingFilter;

import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * JPA implementation of EventRepository.
 */
@Repository
public class JpaEventRepository implements EventRepository {

    private final SpringDataEventRepository springDataEventRepository;
    private final EventMapper eventMapper;

    public JpaEventRepository(
            SpringDataEventRepository springDataEventRepository,
            EventMapper eventMapper) {
        this.springDataEventRepository = springDataEventRepository;
        this.eventMapper = eventMapper;
    }

    @Override
    public Event save(Event event) {
        EventEntity eventEntity = eventMapper.toEntity(event);
        // Set back-reference on the owning side of the bidirectional @ManyToOne relationship.
        // Without this, JPA won't populate the event_id FK on new ScheduleItemEntity rows.
        if (eventEntity.getScheduleItems() != null) {
            eventEntity.getScheduleItems().forEach(item -> item.setEventEntity(eventEntity));
        }
        EventEntity savedEntity = springDataEventRepository.save(eventEntity);
        return eventMapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Event> findById(UUID id) {
        return springDataEventRepository.findById(id)
                .map(eventMapper::toDomain);
    }

    @Override
    public Optional<Event> findByAliasName(String aliasName) {
        return springDataEventRepository.findByAliasName(aliasName)
                .map(eventMapper::toDomain);
    }

    @Override
    public Optional<UUID> findIdByAliasName(String aliasName) {
        return springDataEventRepository.findIdByAliasEntity_AliasName(aliasName);
    }

    @Override
    public List<Event> findAllActiveEvents() {
        return springDataEventRepository.findAllActiveEvents()
                .stream()
                .map(eventMapper::toDomain)
                .toList();
    }

    @Override
    public List<Event> findByStatus(EventStatus status) {
        return springDataEventRepository.findByStatus(status)
                .stream()
                .map(eventMapper::toDomain)
                .toList();
    }

    @Override
    public List<Event> findByPlaceId(UUID placeId) {
        return springDataEventRepository.findByPlaceId(placeId)
                .stream()
                .map(eventMapper::toDomain)
                .toList();
    }

    @Override
    public List<Event> findUpcomingEvents(LocalDateTime afterDate) {
        return springDataEventRepository.findUpcomingEvents(afterDate)
                .stream()
                .map(eventMapper::toDomain)
                .toList();
    }

    @Override
    public List<Event> findByOwnerAccountId(UUID ownerAccountId) {
        return springDataEventRepository.findByOwnerAccountId(ownerAccountId)
                .stream()
                .map(eventMapper::toDomain)
                .toList();
    }

    @Override
    public Page<Event> findByOwnerAccountId(java.util.UUID ownerAccountId, Pageable pageable) {
        return springDataEventRepository.findByOwnerAccountIdOrderByStartDateDesc(ownerAccountId, pageable)
                .map(eventMapper::toDomain);
    }

    @Override
    public Page<Event> findListedByOwnerAliasName(String ownerAliasName, Pageable pageable) {
        return springDataEventRepository.findByOwnerAlias_AliasNameAndListedOnProfileTrueOrderByStartDateDesc(ownerAliasName, pageable)
                .map(eventMapper::toDomain);
    }

    @Override
    public Page<Event> findListedByOwnerAliasName(String ownerAliasName, Pageable pageable, EventListingFilter filter) {
        var spec = EventSpecifications.listedByOwnerAliasWithFilter(ownerAliasName, filter);
        var page = springDataEventRepository.findAll(spec, pageable);
        return page.map(eventMapper::toDomain);
    }

    @Override
    public List<Event> findAllByAliasNameIn(Collection<String> aliasNames) {
        if (aliasNames == null || aliasNames.isEmpty()) {
            return List.of();
        }
        return springDataEventRepository.findAllByAliasNameIn(aliasNames)
                .stream()
                .map(eventMapper::toDomain)
                .toList();
    }

    @Override
    public List<Event> findApprovedChildEvents(String parentAliasName) {
        return springDataEventRepository.findApprovedChildEvents(parentAliasName)
                .stream()
                .map(eventMapper::toDomain)
                .toList();
    }

    @Override
    public List<Event> findByParticipantAccountId(UUID accountId) {
        return springDataEventRepository.findByConfirmedParticipant(accountId)
                .stream()
                .map(eventMapper::toDomain)
                .toList();
    }

    @Override
    public List<Event> findUpcomingByParticipantAccountId(UUID accountId, LocalDateTime cutoff) {
        return springDataEventRepository.findUpcomingByConfirmedParticipant(accountId, cutoff)
                .stream()
                .map(eventMapper::toDomain)
                .toList();
    }

    @Override
    public List<Event> findPastByParticipantAccountId(UUID accountId, LocalDateTime cutoff) {
        return springDataEventRepository.findPastByConfirmedParticipant(accountId, cutoff)
                .stream()
                .map(eventMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<String> findAliasNameById(UUID id) {
        return springDataEventRepository.findAliasNameById(id);
    }

    @Override
    public List<Event> findPublishedOrOngoingByAliasNameIn(Set<String> aliasNames, int limit) {
        if (aliasNames == null || aliasNames.isEmpty()) return List.of();
        return springDataEventRepository.findPublishedOrOngoingByAliasNameIn(aliasNames, Pageable.ofSize(limit))
                .stream()
                .map(eventMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<String> findPhotoUrlByAliasName(String aliasName) {
        return springDataEventRepository.findPhotoUrlByAliasName(aliasName);
    }

    @Override
    public Map<String, String> findPhotoUrlsByAliasNameIn(java.util.Collection<String> aliasNames) {
        if (aliasNames == null || aliasNames.isEmpty()) return Map.of();
        return springDataEventRepository.findPhotoUrlsByAliasNameIn(aliasNames)
                .stream()
                .filter(row -> row[1] != null)
                .collect(java.util.stream.Collectors.toMap(row -> (String) row[0], row -> (String) row[1], (a, b) -> a));
    }

    @Override
    public void delete(Event event) {
        EventEntity eventEntity = eventMapper.toEntity(event);
        springDataEventRepository.delete(eventEntity);
    }
}
