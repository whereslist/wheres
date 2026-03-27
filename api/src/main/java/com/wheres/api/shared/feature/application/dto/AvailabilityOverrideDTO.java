package com.wheres.api.shared.feature.application.dto;

import java.util.UUID;

public record AvailabilityOverrideDTO(
        UUID id,
        String date,
        String startTime,
        String endTime,
        boolean available
) {}
