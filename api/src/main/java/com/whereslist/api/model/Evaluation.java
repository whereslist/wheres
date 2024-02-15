package com.whereslist.api.model;

import com.whereslist.api.model.enumerator.PriceRange;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * An evaluation about a resource given by a client. Can be null.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
@Entity
@Table(name = "evaluations")
public final class Evaluation {

	/** The unique identifier of the evaluation. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** The rating between 1 and 10 given by a client. */
	@Max(value = 10, message = "The score must be at most 10")
	@Min(value = 1, message = "The score must be at least 1")
	private Integer rating;

	/** (Optional) The price range given by a user. */
	@Column(length = 20)
	@Enumerated(EnumType.STRING)
	private PriceRange priceRange;

	/**
	 * A commentary given by a client, with a max limit of 120 characters.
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
