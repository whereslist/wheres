package com.wheres.api.shared.feature.application.dto;

public record PublicAvailabilityRuleDTO(
        String dayOfWeek,
        String startTime,
        String endTime
) {}
