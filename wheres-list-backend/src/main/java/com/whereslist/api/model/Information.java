package com.whereslist.api.model;

import jakarta.persistence.Embeddable;
import jakarta.validation.Valid;

/**
 *
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
@Embeddable
public final class Information {

	@Valid
	private Schedule schedule;

	@Valid
	private Review review;

	public Information() {
	}

	public Information(Schedule schedule, Review review) {
		this.schedule = schedule;
		this.review = review;
	}

	public Schedule getSchedule() {
		return schedule;
	}

	public void setSchedule(Schedule schedule) {
		this.schedule = schedule;
	}

	public Review getReview() {
		return review;
	}

	public void setReview(Review review) {
		this.review = review;
	}

}
