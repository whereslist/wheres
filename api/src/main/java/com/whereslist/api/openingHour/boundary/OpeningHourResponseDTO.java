package com.whereslist.api.openingHour.boundary;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalTime;

public record OpeningHourResponseDTO(
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "HH:mm") LocalTime openingTime,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "HH:mm") LocalTime closingTime
) {
}