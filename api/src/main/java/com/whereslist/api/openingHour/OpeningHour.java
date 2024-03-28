package com.whereslist.api.openingHour;

import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * The opening and closing time on a day of the week. Can be null.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
@Entity
@Table(name = "opening_hours")
public final class OpeningHour {

	/** The unique identifier of the opening hour. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/* The day of the week. */
	@Column(name = "day_of_week", nullable = false)
	@Min(value = 1, message = "The day must be at least 1")
	@Max(value = 7, message = "The day must be at most 7")
	private int dayOfWeek;

	/* The opening time in a period of the day. */
	@Column(length = 5, nullable = false)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "HH:mm")
	private LocalTime openingTime;

	/* The closing time in a period of the day. */
	@Column(length = 5, nullable = false)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "HH:mm")
	private LocalTime closingTime;

	/** Constructs an OpeningHour without arguments. */
	public OpeningHour() {
	}

	public OpeningHour(int dayOfWeek, LocalTime openingTime, LocalTime closingTime) {
		this.dayOfWeek = dayOfWeek;
		this.openingTime = openingTime;
		this.closingTime = closingTime;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public int getDayOfWeek() {
		return dayOfWeek;
	}

	public void setDayOfWeek(int dayOfWeek) {
		this.dayOfWeek = dayOfWeek;
	}

	public LocalTime getOpeningTime() {
		return openingTime;
	}

	public void setOpeningTime(LocalTime openingTime) {
		this.openingTime = openingTime;
	}

	public LocalTime getClosingTime() {
		return closingTime;
	}

	public void setClosingTime(LocalTime closingTime) {
		this.closingTime = closingTime;
	}

}
