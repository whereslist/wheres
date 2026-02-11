package com.wheres.api.event.application.dto;

import com.wheres.api.event.domain.entity.Event;

/**
 * Output DTO for event operations that include follow status.
 */
public record EventOutput(
        Event event,
        boolean isFollowing,
        boolean isConfirmed,
        boolean isFavorite
) {
}
