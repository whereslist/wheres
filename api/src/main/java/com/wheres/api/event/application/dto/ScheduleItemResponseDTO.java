package com.wheres.api.event.application.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record ScheduleItemResponseDTO(
        UUID id,
        String name,
        String description,
        LocalDateTime startDateTime,
        LocalDateTime endDateTime,
        Integer orderIndex,
        String personAliasName,
        String personName
) {}
