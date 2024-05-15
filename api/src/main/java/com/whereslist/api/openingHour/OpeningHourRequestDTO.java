package com.whereslist.api.openingHour;

import java.time.LocalTime;

public record OpeningHourRequestDTO(int dayOfWeek, LocalTime openingTime, LocalTime closingTime) {
}
