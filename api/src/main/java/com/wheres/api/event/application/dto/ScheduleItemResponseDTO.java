package com.wheres.api.event.application.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ScheduleItemResponseDTO(
        String name,
        String description,
        LocalDateTime startDateTime,
        LocalDateTime endDateTime,
        Integer orderIndex,
        List<ScheduleParticipantDTO> participants,
        boolean isLive,
        boolean isPast
) {}
