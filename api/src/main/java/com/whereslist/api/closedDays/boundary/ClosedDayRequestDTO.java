package com.whereslist.api.closedDays.boundary;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record ClosedDayRequestDTO(
		@Min(value = 1, message = "The day must be at least 1") @Max(value = 7, message = "The day must be at most 7") int dayOfWeek) {
}
