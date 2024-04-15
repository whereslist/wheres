package com.whereslist.api.address;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.validator.constraints.Length;

import com.whereslist.api.addressLine.AddressLine;
import com.whereslist.api.city.City;
import com.whereslist.api.shared.exception.MaxElementsExceededException;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * A simplified form of an address.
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

	/** The lines of the address. */
	@OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
	private List<AddressLine> addressLines = new ArrayList<>();

	/** (Optional) The number of the unit. */
	@Column(length = 5)
	@Length(max = 5)
	@NotBlank(message = "The number of the unit cannot be blank")
	private String unitNumber;

	/** The postal code of the address. */
	@Column(length = 20, nullable = false)
	@Length(min = 1, max = 20)
	@NotBlank(message = "The postal code cannot be blank")
	private String postalCode;

	/** The city of the address. */
	@ManyToOne(cascade = CascadeType.PERSIST, optional = false)
	@NotNull(message = "The city cannot be null")
	@Valid
	private City city;

	/** The constructor of the object Address without arguments. */
	public Address() {
	}

	/**
	 * Constructs an Address object with the given parameters.
	 * 
	 * @param addressType           (Not yet) The type of the address (e.g. street,
	 *                              avenue, etc.).
	 * @param addressName           The name of the address.
	 * @param number                (Not yet) (Optional) The number of the address.
	 * @param complement            (Optional) The first complement of the address.
	 * @param complementTwo         (Not yet) (Optional)The second complement of the
	 *                              address.
	 * @param additionalComplements (Not yet) (Optional) The additional
	 *                              complement(s) of the address.
	 * @param postalCode            The postal code of the address.
	 */
	public Address(String postalCode) {
		this.postalCode = postalCode;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	/**
	 * Sets the complements of the address.
	 * 
	 * @param additionalComplements the complements to be set
	 * @throws MaxElementsExceededException if the number of complements exceeds 2
	 * 
	 *                                      public void
	 *                                      setAdditionalComplements(Set<String>
	 *                                      additionalComplements) { if
	 *                                      (additionalComplements.size() > 2) {
	 *                                      throw new
	 *                                      MaxElementsExceededException(2); }
	 *                                      this.additionalComplements =
	 *                                      additionalComplements; }
	 */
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
	 * 
	 *                                        public void
	 *                                        addAdditionalComplement(String
	 *                                        complement) { if (complement == null)
	 *                                        { throw new
	 *                                        ArgumentNullException("complement"); }
	 *                                        if (this.additionalComplements ==
	 *                                        null) { this.additionalComplements =
	 *                                        new LinkedHashSet<>(); } if
	 *                                        (this.additionalComplements.contains(complement))
	 *                                        { throw new
	 *                                        ElementAlreadyPresentException("complement");
	 *                                        } if
	 *                                        (this.additionalComplements.size() ==
	 *                                        2) { throw new
	 *                                        MaxElementsExceededException(2); }
	 *                                        this.additionalComplements.add(complement);
	 *                                        }
	 */

	/**
	 * Removes a complement from the address.
	 * 
	 * @param complement the complement to be removed (not null).
	 * @throws ArgumentNullException    if the complement is null.
	 * @throws CollectionEmptyException if the complement collection is empty.
	 * @throws ElementNotFoundException if the complement is not present in the
	 *                                  collection.
	 * 
	 *                                  public void
	 *                                  removeAdditionalComplement(String
	 *                                  complement) { if (complement == null) {
	 *                                  throw new
	 *                                  ArgumentNullException("complement"); } if
	 *                                  (this.additionalComplements == null) {
	 *                                  this.additionalComplements = new
	 *                                  LinkedHashSet<>(); } if
	 *                                  (this.additionalComplements.isEmpty()) {
	 *                                  throw new
	 *                                  CollectionEmptyException("complements"); }
	 *                                  if
	 *                                  (!this.additionalComplements.contains(complement))
	 *                                  { throw new
	 *                                  ElementNotFoundException("complement"); }
	 *                                  additionalComplements.remove(complement); }
	 */
}
