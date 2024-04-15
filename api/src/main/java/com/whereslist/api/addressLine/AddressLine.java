package com.whereslist.api.addressLine;

import org.hibernate.validator.constraints.Length;

import com.whereslist.api.addressType.AddressType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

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

	/** The type of the address, e.g., street, avenue. */
	@OneToOne()
	private AddressType addressType;

	/** The name of the address, e.g., 4th, de mayo. */
	@Column(length = 60, nullable = false)
	@Length(min = 1, max = 60)
	@NotBlank(message = "The name of the address cannot be blank")
	private String name;

	/** (Optional) The number of the address. */
	@Column(length = 5)
	@Length(max = 5)
	private String number;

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

}
