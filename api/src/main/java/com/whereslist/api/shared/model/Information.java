package com.whereslist.api.shared.model;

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

	/** The opening hours of the resource. */
	@Valid
	private WeeklyOpeningHours weeklyOpeningHours;

	/** The evaluation of the resource */
	@Valid
	private Evaluation evaluation;

	public Information() {
	}

	public Information(WeeklyOpeningHours weeklyOpeningHours, Evaluation evaluation) {
		this.weeklyOpeningHours = weeklyOpeningHours;
		this.evaluation = evaluation;
	}

	public WeeklyOpeningHours getWeeklyOpeningHours() {
		return weeklyOpeningHours;
	}

	public void setWeeklyOpeningHours(WeeklyOpeningHours weeklyOpeningHours) {
		this.weeklyOpeningHours = weeklyOpeningHours;
	}

	public Evaluation getEvaluation() {
		return evaluation;
	}

	public void setEvaluation(Evaluation evaluation) {
		this.evaluation = evaluation;
	}

}
