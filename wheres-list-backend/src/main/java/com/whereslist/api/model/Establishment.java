package com.whereslist.api.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.hibernate.validator.constraints.Length;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.exception.ArgumentNullException;
import com.whereslist.api.exception.CollectionEmptyException;
import com.whereslist.api.exception.CollectionNullException;
import com.whereslist.api.exception.ElementAlreadyPresentException;
import com.whereslist.api.exception.ElementNotFoundException;
import com.whereslist.api.exception.MaxElementsExceededException;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapKeyEnumerated;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/**
 * Represents a commercial or non-commercial establishment.
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
@Entity
@Table(name = "establishment", uniqueConstraints = { @UniqueConstraint(columnNames = { "name", "address_id" }) })
public class Establishment {

	/** The unique identifier of the establishment. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** The name of the establishment. */
	@Column(length = 60, nullable = false)
	@Length(min = 1, max = 60)
	@NotEmpty(message = "The name of the establishment cannot be empty")
	private String name;

	/** The address of the establishment. */
	@JoinColumn(name = "address_id", unique = true)
	@NotNull(message = "The address cannot be null")
	@OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER, optional = false, orphanRemoval = true)
	@Valid
	private Address address;

	/** The call number of the establishment. Can be null. */
	@Embedded
	@Valid
	private CallNumber callNumber;

	/** The category of the establishment. */
	@JoinColumn(name = "category_id")
	@ManyToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER, optional = false)
	@NotNull(message = "The category cannot be null")
	@Valid
	private Category category;

	/** The opening hours of the establishment. Can be null. */
	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
	@JoinTable(name = "establishment_opening_hours", joinColumns = {
			@JoinColumn(name = "establishment_id", referencedColumnName = "id") }, inverseJoinColumns = {
					@JoinColumn(name = "opening_hour_id", referencedColumnName = "id") })
	@MapKeyEnumerated(EnumType.STRING)
	private Map<Week, OpeningHour> openingHours = new TreeMap<>();

	/** The evaluations of the establishment given by the users. Can be null. */
	@JsonIgnore
	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "establishment")
	private List<Evaluation> evaluations = new ArrayList<>();

	/** The average of the evaluations of the establishment. Can be null. */
	private int score;

	/** The average of the price ranges of the establishment. Can be null. */
	private String priceRange;

	/** The characteristics of the establishment. Can be null. */
	@CollectionTable(name = "establishment_characteristics", joinColumns = @JoinColumn(name = "establishment_id"))
	@Column(length = 40)
	@ElementCollection
	@Enumerated(EnumType.STRING)
	private Set<Characteristic> characteristics = new HashSet<>();

	/** The services offered by an establishment. Can be null. */
	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
	private Set<Service> services;

	@Column(length = 20)
	@Enumerated(EnumType.STRING)
	/** The status of functioning of the establishment. Can be null. */
	private Status status;

	/** Indicates whether the establishment is commercial. False by default. */
	@Column(columnDefinition = "boolean default false", nullable = false)
	private boolean isCommercial;

	/** Indicates whether the establishment is mobile or not. False by default. */
	@Column(columnDefinition = "boolean default false", nullable = false)
	private boolean isMobile;

	/** Constructs an Establishment without arguments. */
	public Establishment() {
	}

	public Establishment(Long id, String name, Address address, CallNumber callNumber, Category category,
			Map<Week, OpeningHour> openingHours, List<Evaluation> evaluations, int score, String priceRange,
			Set<Characteristic> characteristics, Set<Service> services, Status status, boolean isCommercial,
			boolean isMobile) {
		this.id = id;
		this.name = name;
		this.address = address;
		this.callNumber = callNumber;
		this.category = category;
		this.openingHours = openingHours;
		this.evaluations = evaluations;
		this.score = score;
		this.priceRange = priceRange;
		this.characteristics = characteristics;
		this.services = services;
		this.status = status;
		this.isCommercial = isCommercial;
		this.isMobile = isMobile;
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

	public Address getAddress() {
		return address;
	}

	public void setAddress(Address address) {
		this.address = address;
	}

	public CallNumber getCallNumber() {
		return callNumber;
	}

	public void setCallNumber(CallNumber callNumber) {
		this.callNumber = callNumber;
	}

	public Category getCategory() {
		return category;
	}

	public void setCategory(Category category) {
		this.category = category;
	}

	public Map<Week, OpeningHour> getOpeningHours() {
		return openingHours;
	}

	public void setOpeningHours(Map<Week, OpeningHour> openingHours) {
		this.openingHours = openingHours;
	}

	public List<Evaluation> getEvaluations() {
		return evaluations;
	}

	public void setEvaluations(List<Evaluation> evaluations) {
		this.evaluations = evaluations;
		updateScore();
		updatePriceRange();
	}

	public int getScore() {
		return score;
	}

	public void setScore(int score) {
		this.score = score;
	}

	public String getPriceRange() {
		return priceRange;
	}

	public void setPriceRange(String priceRange) {
		this.priceRange = priceRange;
	}

	public Set<Characteristic> getCharacteristics() {
		return characteristics;
	}

	public void setCharacteristics(Set<Characteristic> characteristics) {
		this.characteristics = characteristics;
	}

	public Set<Service> getServices() {
		return services;
	}

	public void setServices(Set<Service> services) {
		this.services = services;
	}

	public Status getStatus() {
		return status;
	}

	public void setStatus(Status status) {
		this.status = status;
	}

	public boolean isCommercial() {
		return isCommercial;
	}

	public void setCommercial(boolean isCommercial) {
		this.isCommercial = isCommercial;
	}

	public boolean isMobile() {
		return isMobile;
	}

	public void setMobile(boolean isMobile) {
		this.isMobile = isMobile;
	}

	/**
	 * Adds the opening hours for a specific day of the week.
	 * 
	 * @param dayOfWeek   the day of the week for the opening hours.
	 * @param openingHour the opening and closing time for the day of the week.
	 * @throws ArgumentNullException          if the day of the week or opening hour
	 *                                        is null.
	 * @throws CollectionNullException        if the opening hours collection is
	 *                                        null.
	 * @throws ElementAlreadyPresentException if the opening hours for the specified
	 *                                        day of the week already exists.
	 * @throws MaxElementsExceededException   if the maximum number of opening hours
	 *                                        is reached.
	 * @throws ArgumentNullException          if the opening or closing time is
	 *                                        null.
	 * @throws IllegalArgumentException       if the closing time is earlier than
	 *                                        the opening time or if the closing
	 *                                        time is earlier than the opening time
	 *                                        of the previous opening hours.
	 */
	public void addOpeningHours(Week dayOfWeek, OpeningHour openingHour) {
		if (dayOfWeek == null) {
			throw new ArgumentNullException("dayOfWeek");
		}
		if (openingHour == null) {
			throw new ArgumentNullException("openingHour");
		}
		if (this.openingHours == null) {
			this.openingHours = new TreeMap<>();
		}
		if (this.openingHours.containsKey(dayOfWeek)) {
			throw new ElementAlreadyPresentException(dayOfWeek.getDescription());
		}
		if (this.openingHours.size() == 7) {
			throw new MaxElementsExceededException(7, "opening hours");
		}
		if (openingHour.getOpeningTime() == null) {
			throw new ArgumentNullException("openingTime");
		}
		if (openingHour.getClosingTime() == null) {
			throw new ArgumentNullException("closingTime");
		}
		if (openingHour.getOpeningTime().isAfter(openingHour.getClosingTime())) {
			throw new IllegalArgumentException("Closing time cannot be earlier than opening time.");
		}
		if (this.openingHours.get(dayOfWeek).getOpeningTime().isAfter(openingHour.getClosingTime())) {
			throw new IllegalArgumentException("Closing time cannot be earlier than opening time.");
		}

		this.openingHours.put(dayOfWeek, openingHour);
	}

	/**
	 * Removes the opening hours for a specific day of the week.
	 * 
	 * @param dayOfWeek the day of the week for the opening hours to remove.
	 * @throws ArgumentNullException    if the day of the week is null.
	 * @throws CollectionNullException  if the opening hours collection is null.
	 * @throws CollectionEmptyException if the opening hours collection is empty.
	 * @throws ElementNotFoundException if the opening hours for the specified day
	 *                                  of the week does not exist.
	 */
	public void removeOpeningHours(Week dayOfWeek) {
		if (dayOfWeek == null) {
			throw new ArgumentNullException("dayOfWeek");
		}
		if (this.openingHours == null) {
			throw new CollectionNullException("openingHours");
		}
		if (this.openingHours.isEmpty()) {
			throw new CollectionEmptyException("openingHours");
		}
		if (!this.openingHours.containsKey(dayOfWeek)) {
			throw new ElementNotFoundException(dayOfWeek.getDescription());
		}
		this.openingHours.remove(dayOfWeek);
	}

	// Just to test
	public void addEvaluation(Evaluation evaluation) {
		if (evaluation == null) {
			throw new ArgumentNullException("evaluation");
		}
		if (this.evaluations == null) {
			this.evaluations = new ArrayList<>();
		}
		this.evaluations.add(evaluation);
		updateScore();
		updatePriceRange();
	}

	// Just to test
	public void removeEvaluation(Evaluation evaluation) {
		if (evaluation == null) {
			throw new ArgumentNullException("evaluation");
		}
		if (this.evaluations == null) {
			throw new CollectionNullException("evaluations");
		}

		if (this.evaluations.isEmpty()) {
			throw new CollectionEmptyException("evaluations");
		}
		if (!this.evaluations.contains(evaluation)) {
			throw new ElementNotFoundException("evaluation");
		}
		evaluations.remove(evaluation);
		updateScore();
		updatePriceRange();
	}

	/**
	 * Updates the score to an integer average of the score.
	 */
	private void updateScore() {
		this.score = new BigDecimal(evaluations.stream().mapToInt(Evaluation::getRating).sum())
				.divide(new BigDecimal(evaluations.size()), RoundingMode.HALF_UP).intValue();
	}

	/**
	 * Updates the price range.
	 */
	private void updatePriceRange() {
		Map<PriceRange, Integer> priceRangeCount = new HashMap<>();

		for (Evaluation evaluation : evaluations) {
			PriceRange currentPriceRange = evaluation.getPriceRange();
			priceRangeCount.put(currentPriceRange, priceRangeCount.getOrDefault(currentPriceRange, 0) + 1);
		}

		PriceRange mostFrequentPriceRange = null;
		int maxCount = 0;

		for (Map.Entry<PriceRange, Integer> entry : priceRangeCount.entrySet()) {
			if (entry.getValue() > maxCount) {
				mostFrequentPriceRange = entry.getKey();
				maxCount = entry.getValue();
			}
		}

		this.priceRange = mostFrequentPriceRange.toString();
	}

	/**
	 * Adds a characteristic to the set of characteristics.
	 * 
	 * @param characteristic the characteristic to be added, must not be null.
	 * @throws ArgumentNullException          if the given characteristic is null.
	 * @throws ElementAlreadyPresentException if the given characteristic is already
	 *                                        present.
	 * @throws MaxElementsExceededException   if the characteristics exceeds 4.
	 * @throws IllegalArgumentException       if trying to add STUDY_WORK_SPACE
	 *                                        characteristic while KARAOKE or
	 *                                        LIVE_MUSIC are present.
	 */
	public void addCharacteristic(Characteristic characteristic) {
		if (characteristic == null) {
			throw new ArgumentNullException("characteristic");
		}
		if (this.characteristics == null) {
			this.characteristics = new HashSet<>();
		}
		if (this.characteristics.contains(characteristic)) {
			throw new ElementAlreadyPresentException("characteristic");
		}
		if (this.characteristics.size() == 4) {
			throw new MaxElementsExceededException(4, "characteristics");
		}
		if (characteristic == Characteristic.STUDY_WORK_SPACE) {
			if (this.characteristics.contains(Characteristic.KARAOKE)
					|| this.characteristics.contains(Characteristic.LIVE_MUSIC)) {
				throw new IllegalArgumentException(
						"Cannot add space to study or work because karaoke or live music is present.");
			}
		}
		characteristics.add(characteristic);
	}

	/**
	 * Removes a characteristic from the set of characteristics.
	 * 
	 * @param characteristic the characteristic to be removed, must not be null.
	 * @throws ArgumentNullException    if the given characteristic is null.
	 * @throws CollectionEmptyException if the characteristics collection is empty.
	 * @throws ElementNotFoundException if the given characteristic is not present.
	 */
	public void removeCharacteristic(Characteristic characteristic) {
		if (characteristic == null) {
			throw new ArgumentNullException("characteristic");
		}
		if (this.characteristics == null) {
			this.characteristics = new HashSet<>();
		}
		if (this.characteristics.isEmpty()) {
			throw new CollectionEmptyException("characteristics");
		}
		if (!this.characteristics.contains(characteristic)) {
			throw new ElementNotFoundException("characteristic");
		}
		this.characteristics.remove(characteristic);
	}

	/**
	 * Adds a new service to the establishment.
	 * 
	 * @param service the service to be added.
	 * @throws ArgumentNullException          if the service is null.
	 * @throws ElementAlreadyPresentException if the service is already present in
	 *                                        the establishment's services.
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
			throw new MaxElementsExceededException(4, "services");
		}
		if (service.getName() == null && service.getPrice() != null) {
			throw new IllegalArgumentException("Cannot add a price without a service.");
		}
		services.add(service);
	}

	/**
	 * Removes a service from the establishment.
	 * 
	 * @param service the service to be removed.
	 * @throws ArgumentNullException    if the service is null.
	 * @throws CollectionEmptyException if there are no services in the
	 *                                  establishment.
	 * @throws ElementNotFoundException if the service is not found in the
	 *                                  establishment's services.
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