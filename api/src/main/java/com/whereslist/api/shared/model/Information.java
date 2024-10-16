package com.whereslist.api.shared.model;

import com.whereslist.api.closedDays.entity.WeeklyClosedDays;
import com.whereslist.api.openingHour.entity.WeeklyOpeningHours;
import jakarta.persistence.Embeddable;
import jakarta.validation.Valid;

/**
 * Represents the information of the resource.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
@Embeddable
public final class Information {

	/** (Optional) The opening hours of the resource. */
	@Valid
	private WeeklyOpeningHours weeklyOpeningHours = new WeeklyOpeningHours();

	/** (Optional) The closed days of the resource. */
	@Valid
	private WeeklyClosedDays weeklyClosedDays = new WeeklyClosedDays();

	/**
	 * (Optional) The evaluation of the resource
	 * 
	 * @Valid private Evaluation evaluation;
	 */
	public Information() {
	}

	public Information(WeeklyOpeningHours weeklyOpeningHours) {
		this.weeklyOpeningHours = weeklyOpeningHours;

	}

	public WeeklyOpeningHours getWeeklyOpeningHours() {
		return weeklyOpeningHours;
	}

	public void setWeeklyOpeningHours(WeeklyOpeningHours weeklyOpeningHours) {
		this.weeklyOpeningHours = weeklyOpeningHours;
	}

	public WeeklyClosedDays getWeeklyClosedDays() {
		return weeklyClosedDays;
	}

	public void setWeeklyClosedDays(WeeklyClosedDays weeklyClosedDays) {
		this.weeklyClosedDays = weeklyClosedDays;
	}

}
