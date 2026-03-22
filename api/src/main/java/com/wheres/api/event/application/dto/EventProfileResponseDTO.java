package com.wheres.api.event.application.dto;

import com.wheres.api.address.application.dto.AddressResponseDTO;
import com.wheres.api.event.domain.model.EventStatus;
import com.wheres.api.event.domain.model.EventType;
import com.wheres.api.event.domain.model.VinculationMode;
import com.wheres.api.shared.feature.application.dto.ProfileDTO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for event profile response.
 */
public record EventProfileResponseDTO(
        ProfileDTO profile,
        String aliasName,
        String about,
        String ownerAliasName,
        LocalDateTime startDate,
        LocalDateTime endDate,
        EventType eventType,
        EventStatus status,
        Integer capacity,
        Integer confirmedCount,
        String externalUrl,
        String placeAliasName,
        String placeName,
        String addressFormatted,
        AddressResponseDTO address,
        String timezone,
        boolean isPast,
        boolean isFull,
        boolean isHappening,
        boolean isFollowing,
        boolean isConfirmed,
        boolean isFavorite,
        long followersCount,
        boolean isListedOnProfile,

        // ── Hierarchy fields ──────────────────────────────────────────────────

        /** Alias name of the parent event. Null for top-level events. */
        String parentAliasName,

        /** Display name of the parent event, resolved server-side. Null for top-level events. */
        String parentName,

        /** Controls how this event accepts incoming child event link requests. */
        VinculationMode vinculationMode,

        /** Whether the parent event has approved this child event's link. */
        boolean parentApproved,

        // ── Featured participants ─────────────────────────────────────────────

        /**
         * Deduplicated preview of participants drawn from all schedule items.
         * Limited to 5 entries so the profile face can render avatar circles
         * without a separate schedule fetch.
         */
        List<ScheduleParticipantDTO> featuredParticipants
) {
}
