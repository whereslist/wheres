package com.whereslist.api.openingHour.application.dto;

import com.whereslist.api.shared.validation.annotation.ValidDay;

public record ClosedDayRequestDTO(
        @ValidDay Integer dayOfWeek
) {
}
