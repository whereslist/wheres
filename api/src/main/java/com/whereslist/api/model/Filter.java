package com.whereslist.api.model;

import java.util.HashSet;
import java.util.Set;

import com.whereslist.api.exception.ArgumentNullException;
import com.whereslist.api.exception.CollectionEmptyException;
import com.whereslist.api.exception.ElementAlreadyPresentException;
import com.whereslist.api.exception.ElementNotFoundException;
import com.whereslist.api.exception.MaxElementsExceededException;
import com.whereslist.api.model.enumerator.Characteristic;
import com.whereslist.api.model.enumerator.OperationalStatus;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;

/**
 *
 * 
 * @since 1.0
 * @author Pedro Lucas
 */
@Embeddable
public final class Filter {

	/** The operational status, e.g., open, closed. */
	@Column(length = 20, name = "status", nullable = false)
	@Enumerated(EnumType.STRING)
	private OperationalStatus status;

	/** Indicates whether it is commercial or not. False by default. */
	@Column(columnDefinition = "boolean default false", nullable = false)
	private boolean isCommercial;

	/** Indicates whether it is mobile or not. False by default. */
	@Column(columnDefinition = "boolean default false", nullable = false)
	private boolean isMobile;

	/** Indicates whether it is a nature or not. False by default. */
	@Column(columnDefinition = "boolean default false", nullable = false)
	private boolean isNature;

	/** Indicates whether it is a residence or not. False by default. */
	@Column(columnDefinition = "boolean default false", nullable = false)
	private boolean isResidence;

	/** Indicates whether it is public a space or not. False by default. */
	@Column(columnDefinition = "boolean default false", nullable = false)
	private boolean isPublicSpace;

	/**
	 * Indicates whether it is place requested by the owner or not. False by
	 * default.
	 */
	@Column(columnDefinition = "boolean default false")
	private boolean isRequested;

	/** (Optional) The characteristics of a place. */
	@CollectionTable(indexes = @Index(name = "idx_characteristic", columnList = "characteristic"), name="places_characteristics")
	@Column(length = 40, name = "characteristic")
	@ElementCollection
	@Enumerated(EnumType.STRING)
	private Set<Characteristic> characteristics = new HashSet<>();

	public Filter() {
	}

	public Filter(OperationalStatus status, boolean isCommercial, boolean isMobile, boolean isNature,
			boolean isResidence, boolean isPublicSpace, boolean isRequested, Set<Characteristic> characteristics) {
		this.status = status;
		this.isCommercial = isCommercial;
		this.isMobile = isMobile;
		this.isNature = isNature;
		this.isResidence = isResidence;
		this.isPublicSpace = isPublicSpace;
		this.isRequested = isRequested;
		this.characteristics = characteristics;
	}

	public OperationalStatus getStatus() {
		return status;
	}

	public void setStatus(OperationalStatus status) {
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
		if (!this.isNature) {
			this.isMobile = isMobile;
		}
	}

	public boolean isNature() {
		return isNature;
	}

	public void setNature(boolean isNature) {
		if (!this.isMobile) {
			this.isNature = isNature;
		}
	}

	public boolean isResidence() {
		return isResidence;
	}

	public void setResidence(boolean isResidence) {
		this.isResidence = isResidence;
	}

	public boolean isPublicSpace() {
		return isPublicSpace;
	}

	public void setPublicSpace(boolean isPublicSpace) {
		this.isPublicSpace = isPublicSpace;
	}

	public boolean isRequested() {
		return isRequested;
	}

	public void setRequested(boolean isRequested) {
		this.isRequested = isRequested;
	}

	public Set<Characteristic> getCharacteristics() {
		return characteristics;
	}

	public void setCharacteristics(Set<Characteristic> characteristics) {
		this.characteristics = characteristics;
	}

	/**
	 * Adds a characteristic to the set of characteristics.
	 * 
	 * @param characteristic The characteristic to be added, must not be null.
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
			throw new ElementAlreadyPresentException("Characteristic");
		}
		if (this.characteristics.size() == 4) {
			throw new MaxElementsExceededException(4);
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

}
