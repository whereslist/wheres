package com.whereslist.api.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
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
	@NotBlank(message = "The name of the establishment cannot be blank")
	private String name;

	/** The address of the establishment. */
	@JoinColumn(name = "address_id", unique = true)
	@NotNull(message = "The address cannot be null")
	@OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER, optional = false, orphanRemoval = true)
	@Valid
	private Address address;

	/** The phone number of the establishment. Can be null. */
	@Embedded
	@Valid
	private PhoneNumber phoneNumber;

	/** The category of the establishment. */
	@JoinColumn(name = "category_id")
	@ManyToOne(cascade = CascadeType.PERSIST, fetch = FetchType.EAGER, optional = false)
	@NotNull(message = "The category cannot be null")
	@Valid
	private Category category;

	/** The opening hours of the establishment. Can be null. */
	//@Column(name = "opening_hour")
	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
	private List<OpeningHour> openingHours = new ArrayList<>();

	/** The evaluations of the establishment given by the users. Can be null. */
	@JsonIgnore
	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "establishment")
	private List<Evaluation> evaluations = new ArrayList<>();

	/** The average of the evaluations of the establishment. Can be null. */
	@Max(value = 10, message = "The score must be at most 10")
	private int score;

	/** The average of the price ranges of the establishment. Can be null. */
	@Column(length = 20)
	private String priceRange;

	/** The characteristics of the establishment. Can be null. */
	@CollectionTable(name = "characteristic", joinColumns = @JoinColumn(name = "establishment_id"))
	@Column(length = 40, name = "characteristic")
	@ElementCollection
	@Enumerated(EnumType.STRING)
	private Set<Characteristic> characteristics = new HashSet<>();

	/** The services offered by an establishment. Can be null. */
	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "establishment", orphanRemoval = true)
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

	public Establishment(Long id, String name, Address address, PhoneNumber phoneNumber, Category category,
			List<OpeningHour> openingHours, List<Evaluation> evaluations, int score, String priceRange,
			Set<Characteristic> characteristics, Set<Service> services, Status status, boolean isCommercial,
			boolean isMobile) {
		this.id = id;
		this.name = name;
		this.address = address;
		this.phoneNumber = phoneNumber;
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

	public List<OpeningHour> getOpeningHours() {
		return openingHours;
	}

	public void setOpeningHours(List<OpeningHour> openingHours) {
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
	 * @throws ArgumentNullException    if the day of the week or opening hour is
	 *                                  null.
	 * @throws ArgumentNullException    if the opening or closing time is null.
	 * @throws IllegalArgumentException if the day of the week is less o equals 0 or
	 *                                  if the closing time is earlier than the
	 *                                  opening time or if the closing time is
	 *                                  earlier than the opening time of the
	 *                                  previous opening hours or if the opening
	 *                                  time is equals the opening time added and/or
	 *                                  the closing time is equals the closing time
	 *                                  added.
	 */
	public void addOpeningHours(int dayOfWeek, OpeningHour openingHour) {
		if (dayOfWeek <= 0) {
			throw new IllegalArgumentException("The day of the week cannot be less or equals 0.");
		}
		if (openingHour == null) {
			throw new ArgumentNullException("openingHour");
		}
		if (this.openingHours == null) {
			this.openingHours = new ArrayList<>();
		}
		LocalTime newOpeningTime = openingHour.getOpeningTime();
		LocalTime newClosingTime = openingHour.getClosingTime();
		if (newOpeningTime == null) {
			throw new ArgumentNullException("openingTime");
		}
		if (newClosingTime == null) {
			throw new ArgumentNullException("closingTime");
		}
		if (newOpeningTime.equals(newClosingTime)) {
			throw new IllegalArgumentException("The entered opening time cannot be equal to the entered closing time.");
		}
		if (newOpeningTime.isAfter(newClosingTime)) {
			throw new IllegalArgumentException("Opening time cannot be later than closing hours.");
		}
		for (OpeningHour currentOpeningHour : this.openingHours) {

			if (currentOpeningHour.getDayOfWeek() == dayOfWeek) {

				LocalTime openingTime = currentOpeningHour.getOpeningTime();
				LocalTime closingTime = currentOpeningHour.getClosingTime();

				/**
				 * E.g. Opening time = 08:00 == Opening time added = 08:00 and/or Closing time =
				 * 12:00 == Closing time add == 12:00.
				 */
				if ((newOpeningTime == openingTime) || (newClosingTime == closingTime)) {
					throw new IllegalArgumentException(
							"The opening time or closing time entered cannot be equals the existing opening or closing times.");
				}
				/**
				 * E.g. Opening time = 08:00 < Opening time added = 10:00 < Closing time =
				 * 12:00.
				 */
				if (newOpeningTime.isAfter(openingTime) && newOpeningTime.isBefore(closingTime)) {
					throw new IllegalArgumentException(
							"The opening time entered cannot be between the existing opening and closing times.");
				}
				/**
				 * E.g. Opening time = 8:00 < Closing time added = 10:00 < Closing time = 12:00
				 */
				if (newClosingTime.isAfter(openingTime) && newClosingTime.isBefore(closingTime)) {
					throw new IllegalArgumentException(
							"The closing time entered cannot be between the existing opening and closing times.");
				}
				/**
				 * E.g. Opening time added = 6:00 < Opening Time = 08:00 < Closing time = 12:00
				 * < Closing time added = 13:00
				 */
				if (newClosingTime.isAfter(closingTime) && newOpeningTime.isBefore(openingTime)) {
					throw new IllegalArgumentException(
							"Opening and closing time must be before existing opening time or after existing closing time.");
				}
			}
		}

		this.openingHours.add(openingHour);
	}

	/**
	 * Removes the opening hours for a specific day of the week.
	 * 
	 * @param dayOfWeek the day of the week for the opening hours to remove.
	 * @throws IllegalArgumentException if the day of the week is less or equals 0.
	 * @throws ArgumentNullException    if the day of the week is null or if opening
	 *                                  hour is null.
	 */
	public void removeOpeningHours(int dayOfWeek, OpeningHour openingHour) {
		if (dayOfWeek <= 0) {
			throw new IllegalArgumentException("The day of the week cannot be less or equals 0.");
		}
		if (openingHour == null) {
			throw new ArgumentNullException("openingHour");
		}
		if (this.openingHours == null) {
			return;
		}

		this.openingHours.removeIf(currentOpeningHour -> currentOpeningHour.getDayOfWeek() == dayOfWeek
				&& currentOpeningHour.getOpeningTime().equals(openingHour.getOpeningTime())
				&& currentOpeningHour.getClosingTime().equals(openingHour.getClosingTime()));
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
		if (mostFrequentPriceRange != null) {
			this.priceRange = mostFrequentPriceRange.toString();
		}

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
		if (characteristic == Characteristic.STUDY_WORK_SPACE && (this.characteristics.contains(Characteristic.KARAOKE)
				|| this.characteristics.contains(Characteristic.LIVE_MUSIC))) {
			throw new IllegalArgumentException(
					"Cannot add space to study or work because karaoke or live music is present.");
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