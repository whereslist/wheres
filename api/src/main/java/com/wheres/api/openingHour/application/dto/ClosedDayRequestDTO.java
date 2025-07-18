package com.wheres.api.openingHour.application.dto;

import com.wheres.api.shared.validation.annotation.ValidDay;

public record ClosedDayRequestDTO(
        @ValidDay Integer dayOfWeek
) {
}
