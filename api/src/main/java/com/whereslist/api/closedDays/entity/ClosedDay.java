package com.whereslist.api.closedDays.entity;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;

@Embeddable
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
@ToString
public final class ClosedDay {

	/** The day of the week. */
	@Min(value = 1, message = "The day must be at least 1")
	@Max(value = 7, message = "The day must be at most 7")
	private int dayOfWeek;

}
