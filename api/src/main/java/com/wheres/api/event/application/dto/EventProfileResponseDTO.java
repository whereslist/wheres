package com.wheres.api.event.application.dto;

import com.wheres.api.address.application.dto.AddressResponseDTO;
import com.wheres.api.event.domain.model.EventStatus;
import com.wheres.api.event.domain.model.EventType;
import com.wheres.api.shared.feature.application.dto.ProfileDTO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for event profile response.
 */
public record EventProfileResponseDTO(
        ProfileDTO profile,
        String aliasName,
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
        List<ScheduleItemResponseDTO> schedule,
        boolean isPast,
        boolean isFull,
        boolean isHappening,
        boolean isFollowing,
        boolean isConfirmed,
        boolean isFavorite
) {
}
