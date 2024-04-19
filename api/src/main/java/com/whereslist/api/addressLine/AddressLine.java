package com.whereslist.api.addressLine;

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
 * The line of an address, with the type, name and number.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
@Entity
@Table(name = "address_lines")
public class AddressLine {

	/** The unique identifier of the address line. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** The name of the address, e.g., 4th, de mayo. */
	@Column(length = 60, nullable = false)
	@Length(min = 1, max = 60)
	@NotBlank(message = "The name of the address cannot be blank")
	private String name;

	/** The district of the address. */
	@ManyToOne(cascade = CascadeType.PERSIST, optional = false)
	@NotNull(message = "The district cannot be null")
	@Valid
	private District district;

	/** (Optional) The postal code. */
	@OneToOne(optional = true)
	@Valid
	private PostalCode postalCode;

	/** Indicates whether the address line is revised or not. False by default. */
	@Column(columnDefinition = "boolean default false", nullable = false)
	private boolean isRevised;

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

	public boolean isRevised() {
		return isRevised;
	}

	public void setRevised(boolean isRevised) {
		this.isRevised = isRevised;
	}

}
