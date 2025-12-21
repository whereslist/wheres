package com.wheres.api.person.domain.event;

import com.wheres.api.person.domain.entity.Person;

import java.util.UUID;

/**
 * Domain event to be published whenever a Person is
 * successfully created or updated.
 *
 * @param personId The ID of the domain entity that was saved.
 */
public record PersonSavedEvent(UUID personId) {
}
