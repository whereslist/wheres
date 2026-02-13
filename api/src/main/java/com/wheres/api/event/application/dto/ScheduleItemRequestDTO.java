package com.wheres.api.event.application.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ScheduleItemRequestDTO(
        String name,
        String description,
        LocalDateTime startDateTime,
        LocalDateTime endDateTime,
        Integer orderIndex,
        List<ScheduleParticipantRequestDTO> participants
) {}
