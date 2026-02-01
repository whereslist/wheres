package com.wheres.api.event.domain.event;

import com.wheres.api.event.domain.entity.Event;

/**
 * Domain event to be published whenever an Event is
 * successfully created or updated.
 *
 * @param event The domain entity that was saved.
 */
public record EventSavedEvent(Event event) {
}
