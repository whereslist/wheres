package com.wheres.api.activity.application.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record ActivitySummaryDTO(
        String slug,
        String title,
        String ownerAliasName,
        String placeAliasName,
        String placeName,
        String addressFormatted,
        boolean free,
        BigDecimal price,
        String currency,
        String firstPhotoUrl,
        int participantCount,
        Instant nextOccurrence,
        boolean happeningNow,
        List<ActivityScheduleDTO> schedules
) {}
