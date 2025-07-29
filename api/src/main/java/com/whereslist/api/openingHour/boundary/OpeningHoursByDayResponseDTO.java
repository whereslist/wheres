package com.whereslist.api.openingHour.boundary;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.List;
import java.util.Map;

public record OpeningHoursByDayResponseDTO(@JsonValue Map<Integer, List<OpeningHourResponseDTO>> hoursByDay) {
}
