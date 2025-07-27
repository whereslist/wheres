package com.wheres.api.person.domain.event;

import com.wheres.api.person.domain.entity.Person;

/**
 * Domain event to be published whenever a Person is
 * successfully created or updated.
 *
 * @param person The domain entity that was saved.
 */
public record PersonSavedEvent(Person person) {
}
