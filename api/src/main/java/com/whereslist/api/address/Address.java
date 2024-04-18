package com.whereslist.api.address;

import org.hibernate.validator.constraints.Length;

import com.whereslist.api.district.District;
import com.whereslist.api.postalCode.PostalCode;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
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

	/** The name of the address, e.g., 4th, de mayo. */
	@Column(length = 60, nullable = false)
	@Length(min = 1, max = 60)
	@NotBlank(message = "The name of the address cannot be blank")
	private String name;

	/** (Optional) The number of the address. */
	@Column(length = 5)
	@Length(max = 5)
	private String number;

	/** (Optional) The number of the unit. */
	@Column(length = 5)
	@Length(max = 5)
	@NotBlank(message = "The number of the unit cannot be blank")
	private String unitNumber;

	/** The district of the address. */
	@ManyToOne(cascade = CascadeType.PERSIST, optional = false)
	@NotNull(message = "The district cannot be null")
	@Valid
	private District district;

	/** The postal code. */
	@OneToOne
	private PostalCode postalCode;

	/** The constructor of the object Address without arguments. */
	public Address() {
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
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

	public District getDistrict() {
		return district;
	}

	public void setDistrict(District district) {
		this.district = district;
	}

	public PostalCode getPostalCode() {
		return postalCode;
	}

	public void setPostalCode(PostalCode postalCode) {
		this.postalCode = postalCode;
	}

}
