package com.whereslist.api.place.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import com.whereslist.api.address.entity.Address;
import com.whereslist.api.addressLine.entity.AddressLine;
import com.whereslist.api.category.entity.Category;
import com.whereslist.api.city.entity.City;
import com.whereslist.api.district.entity.District;
import com.whereslist.api.placeOwner.entity.PlaceOwner;
import com.whereslist.api.service.entity.Service;
import com.whereslist.api.shared.exception.*;
import com.whereslist.api.shared.model.BaseProfile;
import com.whereslist.api.shared.model.Information;
import com.whereslist.api.shared.model.PhoneNumber;
import com.whereslist.api.timezone.entity.TimeZone;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.io.Serial;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

/**
 * Represents a place, which can be a commercial, non-commercial, mobile, nature, a public space and a residence.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "places", indexes = @Index(name = "idx_name", columnList = "name"))
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public final class Place extends BaseProfile {

    @Serial
    private static final long serialVersionUID = -8713574154798481798L;

    @ManyToOne(cascade = CascadeType.PERSIST, optional = false)
    @JsonIgnore
    private PlaceOwner placeOwner;

    /**
     * (Optional) The address of the place.
     */
    @JoinColumn(name = "address_id")
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @Valid
    private Address address;

    /**
     * (Optional) The phone number of the place.
     */
    @Embedded
    private PhoneNumber phoneNumber = new PhoneNumber();

    /**
     * The category of the place.
     */
    @JoinColumn(name = "category_id")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @NotNull(message = "The category cannot be null")
    @Valid
    private Category category;

    /**
     * The information of the place.
     */
    @Embedded
    @Valid
    private Information information = new Information();

    /**
     * The filter of the place, such as status of functioning.
     */
    @Embedded
    @Valid
    @JsonUnwrapped
    private PlaceFilter filter = new PlaceFilter();

    /**
     * (Optional) The services offered by a place.
     */
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private Set<Service> services;

    public boolean isOpen() {
        return Optional.ofNullable(this.getAddress())
                .map(Address::getAddressLine)
                .map(AddressLine::getDistrict)
                .map(District::getCity)
                .map(City::getTimeZone)
                .map(TimeZone::getName)
                .map(timezoneName -> this.getInformation().isOpen(timezoneName))
                .orElse(false);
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