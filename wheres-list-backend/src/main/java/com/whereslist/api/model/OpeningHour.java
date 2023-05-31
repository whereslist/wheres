package com.whereslist.api.model;

import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

/**
 * The opening and closing time of an establishment on a day of the week. Can be
 * null.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
@Entity
public class OpeningHour {

	/** The unique identifier of the opening hour. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** The establishment that has an opening hour. */
	@ManyToOne
	@JoinColumn(name = "establishment_id")
	@JsonIgnore
	private Establishment establishment;
	
	@Column(length = 20)
	@Enumerated(EnumType.STRING)
	private Week dayOfWeek;
	
	@Column(length = 5)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "HH:mm")
	private LocalTime openingTime;
	
	@Column(length = 5)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "HH:mm")
	private LocalTime closingTime;

	/** Constructs an OpeningHour without arguments. */
	public OpeningHour() {
	}
	
	public OpeningHour(Long id, Establishment establishment, Week dayOfWeek, LocalTime openingTime,
			LocalTime closingTime) {
		this.id = id;
		this.establishment = establishment;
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

	public Establishment getEstablishment() {
		return establishment;
	}

	public void setEstablishment(Establishment establishment) {
		this.establishment = establishment;
	}

	public Week getDayOfWeek() {
		return dayOfWeek;
	}

	public void setDayOfWeek(Week dayOfWeek) {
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
