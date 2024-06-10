package com.whereslist.api.closedDays;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@Embeddable
public final class ClosedDay {

	/** The day of the week. */
	@Min(value = 1, message = "The day must be at least 1")
	@Max(value = 7, message = "The day must be at most 7")
	private int dayOfWeek;

	public int getDayOfWeek() {
		return dayOfWeek;
	}

	public void setDayOfWeek(int dayOfWeek) {
		this.dayOfWeek = dayOfWeek;
	}

}
