package com.wheres.api.event.application.dto;

import com.wheres.api.event.domain.model.EventStatus;
import com.wheres.api.event.domain.model.EventType;

import java.time.LocalDateTime;

/**
 * Lightweight DTO for event list views (profile panels, search results).
 */
public record EventSummaryDTO(
        String aliasName,
        String name,
        String photoUrl,
        LocalDateTime startDate,
        LocalDateTime endDate,
        EventType eventType,
        EventStatus status,
        String placeAliasName,
        String placeName,
        String addressFormatted,
        boolean isPast,
        boolean isFull,
        Integer confirmedCount
)
{
}
