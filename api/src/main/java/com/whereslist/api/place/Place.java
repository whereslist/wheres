package com.whereslist.api.place;

import java.util.HashSet;
import java.util.Set;

import org.hibernate.validator.constraints.Length;

import com.whereslist.api.address.Address;
import com.whereslist.api.category.Category;
import com.whereslist.api.placeOwner.PlaceOwner;
import com.whereslist.api.service.Service;
import com.whereslist.api.shared.exception.ArgumentNullException;
import com.whereslist.api.shared.exception.CollectionEmptyException;
import com.whereslist.api.shared.exception.ElementAlreadyPresentException;
import com.whereslist.api.shared.exception.ElementNotFoundException;
import com.whereslist.api.shared.exception.MaxElementsExceededException;
import com.whereslist.api.shared.model.Alias;
import com.whereslist.api.shared.model.Filter;
import com.whereslist.api.shared.model.Information;
import com.whereslist.api.shared.model.PhoneNumber;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Represents a place, which can be a commercial or non-commercial
 * establishment, mobile or not, the nature, a public space, or a residence.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
@Entity
@Table(indexes = @Index(name = "idx_name", columnList = "name"), name = "places", uniqueConstraints = {
		@UniqueConstraint(columnNames = { "name" }) })
public final class Place {

	/** The unique identifier of the place. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@JoinColumn(name = "place_owner_id")
	@ManyToOne(cascade = CascadeType.PERSIST, optional = false)
	private PlaceOwner placeOwner;

	/** The alias of the place. */
	@Embedded
	@Valid
	private Alias alias;

	/** The name of the place. */
	@Column(length = 60, nullable = false)
	@Length(min = 1, max = 60)
	@NotBlank(message = "The name cannot be blank")
	private String name;

	/** (Optional) The photo of the place. */
	@Lob
	@Column(name = "photo")
	private byte[] photo;

	/** The address of the place. */
	@JoinColumn(name = "address_id")
	@NotNull(message = "The address cannot be null")
	@OneToOne(cascade = CascadeType.ALL, optional = false, orphanRemoval = true)
	@Valid
	private Address address;

	/** (Optional) The phone number of the place. */
	@Embedded
	// @Valid
	private PhoneNumber phoneNumber = new PhoneNumber();

	/** The category of the place. */
	@JoinColumn(name = "category_id")
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@NotNull(message = "The category cannot be null")
	@Valid
	private Category category;

	/** The information of the place. */
	@Embedded
	@Valid
	private Information information = new Information();

	/** The filter of the place, such as status of functioning. */
	@Embedded
	@Valid
	private Filter filter;

	/** (Optional) The services offered by an place. */
	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
	private Set<Service> services;

	/** Constructs an Place without arguments. */
	public Place() {
	}

	public Place(Alias alias, String name, byte[] photo, Address address, PhoneNumber phoneNumber, Category category,
			Information information, Filter filter, Set<Service> services) {
		this.alias = alias;
		this.name = name;
		this.photo = photo;
		this.address = address;
		this.phoneNumber = phoneNumber;
		this.category = category;
		this.information = information;
		this.filter = filter;
		this.services = services;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public PlaceOwner getPlaceOwner() {
		return placeOwner;
	}

	public void setPlaceOwner(PlaceOwner placeOwner) {
		this.placeOwner = placeOwner;
	}

	public Alias getAlias() {
		return alias;
	}

	public void setAlias(Alias alias) {
		this.alias = alias;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public byte[] getPhoto() {
		return photo;
	}

	public void setPhoto(byte[] photo) {
		this.photo = photo;
	}

	public Address getAddress() {
		return address;
	}

	public void setAddress(Address address) {
		this.address = address;
	}

	public PhoneNumber getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(PhoneNumber phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public Category getCategory() {
		return category;
	}

	public void setCategory(Category category) {
		this.category = category;
	}

	public Information getInformation() {
		return information;
	}

	public void setInformation(Information information) {
		this.information = information;
	}

	public Filter getFilter() {
		return filter;
	}

	public void setFilter(Filter filter) {
		this.filter = filter;
	}

	/**
	 * Adds a new service to the place.
	 * 
	 * @param service the service to be added.
	 * @throws ArgumentNullException          if the service is null.
	 * @throws ElementAlreadyPresentException if the service is already present in
	 *                                        the place's services.
	 * @throws MaxElementsExceededException   if the maximum number of services has
	 *                                        already been reached.
	 * @throws IllegalArgumentException       if trying to add a price without a
	 *                                        service.
	 */
	public void addService(Service service) {
		if (service == null) {
			throw new ArgumentNullException("service");
		}
		if (this.services == null) {
			this.services = new HashSet<>();
		}
		if (this.services.contains(service)) {
			throw new ElementAlreadyPresentException("service");
		}
		if (this.services.size() == 4) {
			throw new MaxElementsExceededException(4);
		}
		if (service.getName() == null && service.getPrice() != null) {
			throw new IllegalArgumentException("Cannot add a price without a service.");
		}
		services.add(service);
	}

	/**
	 * Removes a service from the place.
	 * 
	 * @param service the service to be removed.
	 * @throws ArgumentNullException    if the service is null.
	 * @throws CollectionEmptyException if there are no services in the place.
	 * @throws ElementNotFoundException if the service is not found in the place's
	 *                                  services.
	 */
	public void removeService(Service service) {
		if (service == null) {
			throw new ArgumentNullException("service");
		}
		if (this.services == null) {
			this.services = new HashSet<>();
		}
		if (this.services.isEmpty()) {
			throw new CollectionEmptyException("services");
		}
		if (!this.services.contains(service)) {
			throw new ElementNotFoundException(service.getName());
		}
		this.services.remove(service);
	}

}