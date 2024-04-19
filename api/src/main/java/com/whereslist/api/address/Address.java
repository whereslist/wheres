package com.whereslist.api.address;

import org.hibernate.validator.constraints.Length;

import com.whereslist.api.addressLine.AddressLine;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * A simplified and redundant form of address.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
@Entity
@Table(name = "addresses")
public class Address {

	/** The unique identifier of the address. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** The address line, with name, district, postal code. */
	@ManyToOne(cascade = CascadeType.PERSIST, optional = false)
	@NotNull(message = "The address line cannot be null")
	@Valid
	private AddressLine addressLine;

	/** (Optional) The number of the address. */
	@Column(length = 5)
	@Length(max = 5)
	private String number;

	/** (Optional) The number of the unit. */
	@Column(length = 5)
	@Length(max = 5)
	@NotBlank(message = "The number of the unit cannot be blank")
	private String unitNumber;

	/** The constructor of the object Address without arguments. */
	public Address() {
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public AddressLine getAddressLine() {
		return addressLine;
	}

	public void setAddressLine(AddressLine addressLine) {
		this.addressLine = addressLine;
	}

	public String getNumber() {
		return number;
	}

	public void setNumber(String number) {
		this.number = number;
	}

	public String getUnitNumber() {
		return unitNumber;
	}

	public void setUnitNumber(String unitNumber) {
		this.unitNumber = unitNumber;
	}

}
