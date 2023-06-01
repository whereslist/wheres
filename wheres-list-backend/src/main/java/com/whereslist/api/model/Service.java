package com.whereslist.api.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

/**
 * The services offered and their respective prices. Can be null.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
@Entity
public class Service {

	/** The unique identifier of the service. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** The establishment that provides the service. */
	@ManyToOne
	@JsonIgnore
	private Establishment establishment;

	/** The name of the service. */
	@Column(length = 30, nullable = false, unique = true)
	private String name;

	/** The price of the service. Can be null. */
	@Embedded
	private Price price;

	/** Constructs a Service without arguments. */
	public Service() {
	}

	/**
	 * Constructs a Service with the given id, establishment, name, and price.
	 * 
	 * @param id            The id of the service
	 * @param establishment The establishment where the service is provided
	 * @param name          The name of the service
	 * @param price         The price of the service
	 */
	public Service(Long id, Establishment establishment, String name, Price price) {
		this.id = id;
		this.establishment = establishment;
		this.name = name;
		this.price = price;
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

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Price getPrice() {
		return price;
	}

	public void setPrice(Price price) {
		this.price = price;
	}
}