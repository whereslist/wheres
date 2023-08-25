package com.whereslist.api.model;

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
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * An evaluation about an establishment given by a user. Can be null.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
@Entity
public class Evaluation {

	/** The unique identifier of the evaluation. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne
	@JoinColumn(name = "establishment_id")
	@JsonIgnore 
	@Valid 
	private Establishment establishment;

	/** The rating between 1 and 10 given by a user. */
	@Min(value = 1, message = "The score must be at least 1")
	@Max(value = 10, message = "The score must be at most 10")
	private Integer rating;

	/** The price range given by a user. */
	@Column(length = 20, nullable = false)
	@Enumerated(EnumType.STRING)
	private PriceRange priceRange;

	/**
	 * A commentary about the establishment given by a user, with a max limit of 120
	 * characters.
	 */
	// private String commentary;

	public Evaluation() {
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

	public Integer getRating() {
		return rating;
	}

	public void setRating(Integer rating) {
		this.rating = rating;
	}

	public PriceRange getPriceRange() {
		return priceRange;
	}

	public void setPriceRange(PriceRange priceRange) {
		this.priceRange = priceRange;
	}

}
