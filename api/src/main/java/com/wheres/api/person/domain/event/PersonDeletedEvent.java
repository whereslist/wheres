package com.wheres.api.person.domain.event;

import com.wheres.api.person.domain.entity.Person;

/**
 * Domain event to be published whenever a Person is
 * successfully deleted.
 *
 * @param person The domain entity that was deleted.
 */
public record PersonDeletedEvent(Person person) {
}
