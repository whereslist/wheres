package com.whereslist.api.openingHour.application.dto;

import java.time.LocalTime;

public record OpeningHourRequestDTO(
        int dayOfWeek,
        LocalTime openingTime,
        LocalTime closingTime
) {
}
