package com.wheres.api.event.application.dto;

import com.wheres.api.address.application.dto.AddressResponseDTO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO for a single schedule item.
 *
 * <p>A schedule item can be either a plain text entry (activity, performance, etc.)
 * or a link to a child event. Callers should use {@code childEventAliasName != null}
 * to distinguish the two types and render them accordingly.</p>
 */
public record ScheduleItemResponseDTO(
        String name,
        String description,
        LocalDateTime startDateTime,
        LocalDateTime endDateTime,
        Integer orderIndex,
        List<ScheduleParticipantDTO> participants,
        boolean isLive,
        boolean isPast,

        // ── Hierarchy fields ──────────────────────────────────────────────────

        /**
         * Alias name of the linked child event. Null for plain text items.
         * Use this to build the navigation URL to the sub-event's profile.
         */
        String childEventAliasName,

        /**
         * Display name of the linked child event, resolved from the child event's
         * profile. Null when {@code childEventAliasName} is null or the event was
         * not found (graceful degradation: item falls back to plain text).
         */
        String childEventName,

        /**
         * Secure (temporary) photo URL of the linked child event. Null when no
         * child event is linked or the child event has no photo.
         */
        String childEventPhotoUrl,

        // ── Location override fields ──────────────────────────────────────────

        /**
         * Optional free-text location label for this specific schedule item.
         * Shown to the user instead of (or alongside) the parent event's address.
         */
        String locationName,

        /**
         * Full address of the linked child event. Populated by the presenter when
         * {@code childEventAliasName} resolves to an approved event. Null otherwise.
         */
        AddressResponseDTO location
) {}
