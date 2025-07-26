package com.wheres.api.openingHour.application.dto;

import java.time.LocalTime;

public record OpeningHourDTO(
        int dayOfWeek,
        LocalTime openingTime,
        LocalTime closingTime
) {
}
