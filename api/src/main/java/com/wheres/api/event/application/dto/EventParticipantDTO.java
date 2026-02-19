package com.wheres.api.event.application.dto;

/**
 * Lightweight profile of a confirmed event attendee.
 */
public record EventParticipantDTO(
        String name,
        String aliasName,
        String photoUrl
) {
}
