package com.whereslist.api.model;

import java.util.LinkedHashSet;
import java.util.Set;

import org.hibernate.validator.constraints.Length;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.exception.ArgumentNullException;
import com.whereslist.api.exception.CollectionEmptyException;
import com.whereslist.api.exception.ElementAlreadyPresentException;
import com.whereslist.api.exception.ElementNotFoundException;
import com.whereslist.api.exception.MaxElementsExceededException;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * The address of an establishment.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
@Entity
public class Address {

	/** The unique identifier of the address. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** The establishment located at address. */
	@OneToOne(mappedBy = "address")
	@JsonIgnore
	private Establishment establishment;

	/** The city where the establishment is located. */
	@Column(length = 60, nullable = false)
	@Length(min = 1, max = 60)
	@NotEmpty(message = "The city cannot be empty")
	private String city;

	/** The type of the address, e.g., street, avenue. */
	@Column(length = 20, nullable = false)
	@Length(min = 1, max = 20)
	@NotEmpty(message = "The type of the address cannot be empty")
	private String addressType;

	/** The name of the address, e.g., 4th, de mayo. */
	@Column(length = 40, nullable = false)
	@Length(min = 1, max = 40)
	@NotEmpty(message = "The name of the address cannot be empty")
	private String addressName;

	/** The number of the address. Can be null. */
	@Max(value = 30000, message = "The number of the address must be less than or equal to 30000")
	@PositiveOrZero(message = "The number of the address must be positive")
	private Integer number;

	/** The complements of the address, with maximum 2 values. Can be null. */
	@CollectionTable(name = "address_complements", joinColumns = @JoinColumn(name = "address_id"))
	@Column(name = "complement", length = 20)
	@ElementCollection(fetch = FetchType.LAZY, targetClass = String.class)
	@Size(max = 2, message = "The address can have at most 2 complements")
	private Set<String> complements;

	/** The postal code of the address. */
	@Column(length = 20, nullable = false)
	@Length(min = 1, max = 20)
	@NotEmpty(message = "The postal code cannot be empty")
	private String postalCode;

	/** The state where the establishment where located. */
	@Column(length = 30, nullable = false)
	@Length(min = 1, max = 30)
	@NotEmpty(message = "The state cannot be empty")
	private String state;

	/** The country where the establishment where located. */
	@Column(length = 30, nullable = false)
	@Length(min = 1, max = 30)
	@NotEmpty(message = "The country cannot be empty")
	private String country;

	/** The constructor of the object Address without arguments. */
	public Address() {
	}

	/**
	 * Constructs an Address object with the given parameters.
	 * 
	 * @param id            The id of the address.
	 * @param establishment The establishment associated with the address.
	 * @param city          The city of the address.
	 * @param addressType   The type of the address (e.g. street, avenue, etc.).
	 * @param addressName   The name of the address.
	 * @param number        The number of the address.
	 * @param complements   The complement(s) of the address (optional).
	 * @param postalCode    The postal code of the address.
	 * @param state         The state of the address.
	 * @param country       The country of the address.
	 */
	public Address(Long id, Establishment establishment, String city, String addressType, String addressName,
			Integer number, Set<String> complements, String postalCode, String state, String country) {
		this.id = id;
		this.establishment = establishment;
		this.city = city;
		this.addressType = addressType;
		this.addressName = addressName;
		this.number = number;
		this.complements = complements;
		this.postalCode = postalCode;
		this.state = state;
		this.country = country;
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

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getAddressType() {
		return addressType;
	}

	public void setAddressType(String addressType) {
		this.addressType = addressType;
	}

	public String getAddressName() {
		return addressName;
	}

	public void setAddressName(String addressName) {
		this.addressName = addressName;
	}

	public Integer getNumber() {
		return number;
	}

	public void setNumber(Integer number) {
		this.number = number;
	}

	public Set<String> getComplements() {
		return complements;
	}

	/**
	 * Sets the complements of the address.
	 * 
	 * @param complements the complements to be set
	 * @throws MaxElementsExceededException If the number of complements exceeds 2
	 */
	public void setComplements(Set<String> complements) {
		if (complements.size() > 2) {
			throw new MaxElementsExceededException(2, "complements");
		}
		this.complements = complements;

	}

	public String getPostalCode() {
		return postalCode;
	}

	public void setPostalCode(String postalCode) {
		this.postalCode = postalCode;
	}

	public String getState() {
		return state;
	}

	public void setState(String state) {
		this.state = state;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	/**
	 * Adds a complement to the address.
	 * 
	 * @param complement the complement to be added (not null).
	 * @throws ArgumentNullException          if the complement is null.
	 * @throws ElementAlreadyPresentException if the complement is already present.
	 *                                        in the collection.
	 * @throws MaxElementsExceededException   if the maximum number of complements
	 *                                        (2) has already been reached.
	 */
	public void addComplement(String complement) {
		if (complement == null) {
			throw new ArgumentNullException("complement");
		}
		if (this.complements == null) {
			this.complements = new LinkedHashSet<>();
		}
		if (this.complements.contains(complement)) {
			throw new ElementAlreadyPresentException("complement");
		}
		if (this.complements.size() == 2) {
			throw new MaxElementsExceededException(2, "complements");
		}
		this.complements.add(complement);
	}

	/**
	 * Removes a complement from the address.
	 * 
	 * @param complement the complement to be removed (not null).
	 * @throws ArgumentNullException    if the complement is null.
	 * @throws CollectionEmptyException if the complement collection is empty.
	 * @throws ElementNotFoundException if the complement is not present in the
	 *                                  collection.
	 */
	public void removeComplement(String complement) {
		if (complement == null) {
			throw new ArgumentNullException("complement");
		}
		if (this.complements == null) {
			this.complements = new LinkedHashSet<>();
		}
		if (this.complements.isEmpty()) {
			throw new CollectionEmptyException("complements");
		}
		if (!this.complements.contains(complement)) {
			throw new ElementNotFoundException("complement");
		}
		complements.remove(complement);
	}

}
