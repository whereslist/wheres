package com.whereslist.api.openingHour.boundary;

import java.time.LocalTime;

public record OpeningHourRequestDTO(int dayOfWeek, LocalTime openingTime, LocalTime closingTime) {
}
