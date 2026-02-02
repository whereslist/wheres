package com.wheres.api.event.application.dto;

import java.time.LocalDateTime;

public record UpdateEventDetailsRequestDTO(
        String aliasName,
        String name,
        String description,
        LocalDateTime startDate,
        LocalDateTime endDate,
        Integer capacity,
        String externalUrl
) {
}
