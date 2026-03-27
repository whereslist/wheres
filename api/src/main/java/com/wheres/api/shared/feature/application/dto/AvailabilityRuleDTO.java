package com.wheres.api.shared.feature.application.dto;

import java.util.UUID;

public record AvailabilityRuleDTO(
        UUID id,
        String dayOfWeek,
        String startTime,
        String endTime
) {}
