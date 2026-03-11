package com.wheres.api.event.application.dto;

import java.time.LocalDateTime;
import java.util.List;

public record UpdateEventDetailsRequestDTO(
        String aliasName,
        String name,
        String description,
        String ownerAliasName,
        LocalDateTime startDate,
        LocalDateTime endDate,
        Integer capacity,
        String externalUrl,
        Boolean listedOnProfile,
        List<ScheduleItemRequestDTO> schedule
) {
}
