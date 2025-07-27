package com.wheres.api.place.domain.event;

import com.wheres.api.place.domain.entity.Place;

/**
 * Domain event to be published whenever a Place is
 * successfully created or updated.
 *
 * @param place The domain entity that was saved.
 */
public record PlaceSavedEvent(Place place) {
}