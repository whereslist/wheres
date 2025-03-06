package com.whereslist.api.shared.model;

import com.whereslist.api.closedDays.entity.WeeklyClosedDays;
import com.whereslist.api.openingHour.entity.WeeklyOpeningHours;
import jakarta.persistence.Embeddable;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents the information of the resource.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
@Embeddable
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public final class Information {

	/** (Optional) The opening hours of the resource. */
	@Valid
	private WeeklyOpeningHours weeklyOpeningHours = new WeeklyOpeningHours();

	/** (Optional) The closed days of the resource. */
	@Valid
	private WeeklyClosedDays weeklyClosedDays = new WeeklyClosedDays();

}
