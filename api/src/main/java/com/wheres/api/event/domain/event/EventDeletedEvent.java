package com.wheres.api.event.domain.event;

import com.wheres.api.event.domain.entity.Event;

/**
 * Domain event to be published whenever an Event is
 * successfully deleted.
 *
 * @param event The domain entity that was deleted.
 */
public record EventDeletedEvent(Event event) {
}
