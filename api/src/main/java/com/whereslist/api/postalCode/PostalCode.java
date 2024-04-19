package com.whereslist.api.postalCode;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.country.Country;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "postal_codes", uniqueConstraints = { @UniqueConstraint(columnNames = { "code", "country_id" }) })
public final class PostalCode {

	/** The unique identifier of the postal code. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** The postal code. */
	private String code;

	/** The country of the postal code. */
	@JsonIgnore
	@ManyToOne(cascade = CascadeType.PERSIST, optional = false)
	@NotNull(message = "The country cannot be null")
	@Valid
	private Country country;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public Country getCountry() {
		return country;
	}

	public void setCountry(Country country) {
		this.country = country;
	}

}
