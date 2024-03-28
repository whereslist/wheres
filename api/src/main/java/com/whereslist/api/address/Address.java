package com.whereslist.api.address;

import java.util.LinkedHashSet;
import java.util.Set;

import org.hibernate.validator.constraints.Length;

import com.whereslist.api.city.City;
import com.whereslist.api.shared.exception.ArgumentNullException;
import com.whereslist.api.shared.exception.CollectionEmptyException;
import com.whereslist.api.shared.exception.ElementAlreadyPresentException;
import com.whereslist.api.shared.exception.ElementNotFoundException;
import com.whereslist.api.shared.exception.MaxElementsExceededException;

import jakarta.annotation.Nullable;
import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * The address of a resource.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
@Entity
@Table(name = "addresses", uniqueConstraints = {
		@UniqueConstraint(columnNames = { "addressType", "addressName", "complement_one", "postalCode", "city_id" }) })
public class Address {

	/** The unique identifier of the address. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** The type of the address, e.g., street, avenue. */
	@Column(length = 20, nullable = false)
	@Length(min = 1, max = 20)
	@NotEmpty(message = "The type of the address cannot be empty")
	private String addressType;

	/** The name of the address, e.g., 4th, de mayo. */
	@Column(length = 40, nullable = false)
	@Length(min = 1, max = 40)
	@NotBlank(message = "The name of the address cannot be blank")
	private String addressName;

	/** (Optional) The number of the address. */
	@Max(value = 30000, message = "The number of the address must be less than or equal to 30000")
	@PositiveOrZero(message = "The number of the address must be positive")
	private Integer number;

	/** The first complement of the address */
	@Column(name = "complement_one", length = 42)
	@Length(min = 1, max = 42)
	private String complementOne;

	/** (Optional) The second complement of the address. */
	@Column(name = "complement_two", length = 42)
	@Length(min = 1, max = 42)
	private String complementTwo;

	/**
	 * (Optional) The additional complements of the address, with maximum 2 values.
	 */
	@CollectionTable(joinColumns = @JoinColumn(name = "address_id"), name = "addresses_additional_complements")
	@Column(name = "additional_complement", length = 42)
	@ElementCollection(fetch = FetchType.LAZY, targetClass = String.class)
	@Nullable
	@Size(max = 2, message = "The address can have at most 2 additional complements")
	private Set<String> additionalComplements;

	/** The postal code of the address. */
	@Column(length = 20, nullable = false)
	@Length(min = 1, max = 20)
	@NotEmpty(message = "The postal code cannot be empty")
	private String postalCode;

	/** The city of the address. */
	@ManyToOne(cascade = CascadeType.PERSIST, fetch = FetchType.EAGER, optional = false) /* remover cascade */
	@NotNull(message = "The city cannot be null")
	@Valid
	private City city;

	/** The constructor of the object Address without arguments. */
	public Address() {
	}

	/**
	 * Constructs an Address object with the given parameters.
	 * 
	 * @param addressType           The type of the address (e.g. street, avenue,
	 *                              etc.).
	 * @param addressName           The name of the address.
	 * @param number                (Optional) The number of the address.
	 * @param complementOne         The first complement of the address.
	 * @param complementTwo         (Optional)The second complement of the address.
	 * @param additionalComplements (Optional) The additional complement(s) of the
	 *                              address.
	 * @param postalCode            The postal code of the address.
	 */
	public Address(String addressType, String addressName, Integer number, String complementOne, String complementTwo,
			Set<String> additionalComplements, String postalCode) {
		this.addressType = addressType;
		this.addressName = addressName;
		this.number = number;
		this.complementOne = complementOne;
		this.complementTwo = complementTwo;
		this.additionalComplements = additionalComplements;
		this.postalCode = postalCode;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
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

	public String getComplementOne() {
		return complementOne;
	}

	public void setComplementOne(String complementOne) {
		this.complementOne = complementOne;
	}

	public String getComplementTwo() {
		return complementTwo;
	}

	public void setComplementTwo(String complementTwo) {
		this.complementTwo = complementTwo;
	}

	public Set<String> getAdditionalComplements() {
		return additionalComplements;
	}

	/**
	 * Sets the complements of the address.
	 * 
	 * @param additionalComplements the complements to be set
	 * @throws MaxElementsExceededException if the number of complements exceeds 2
	 */
	public void setAdditionalComplements(Set<String> additionalComplements) {
		if (additionalComplements.size() > 2) {
			throw new MaxElementsExceededException(2);
		}
		this.additionalComplements = additionalComplements;
	}

	public String getPostalCode() {
		return postalCode;
	}

	public void setPostalCode(String postalCode) {
		this.postalCode = postalCode;
	}

	public City getCity() {
		return city;
	}

	public void setCity(City city) {
		this.city = city;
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
	public void addAdditionalComplement(String complement) {
		if (complement == null) {
			throw new ArgumentNullException("complement");
		}
		if (this.additionalComplements == null) {
			this.additionalComplements = new LinkedHashSet<>();
		}
		if (this.additionalComplements.contains(complement)) {
			throw new ElementAlreadyPresentException("complement");
		}
		if (this.additionalComplements.size() == 2) {
			throw new MaxElementsExceededException(2);
		}
		this.additionalComplements.add(complement);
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
	public void removeAdditionalComplement(String complement) {
		if (complement == null) {
			throw new ArgumentNullException("complement");
		}
		if (this.additionalComplements == null) {
			this.additionalComplements = new LinkedHashSet<>();
		}
		if (this.additionalComplements.isEmpty()) {
			throw new CollectionEmptyException("complements");
		}
		if (!this.additionalComplements.contains(complement)) {
			throw new ElementNotFoundException("complement");
		}
		additionalComplements.remove(complement);
	}

}
