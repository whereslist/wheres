package com.wheres.api.eventDocument.domain.repository;

import com.wheres.api.event.domain.entity.Event;

import java.util.UUID;

public interface EventDocumentRepository {
    void save(Event event, Long followerCount);

    void delete(UUID eventId);
}
