package com.whereslist.api.place.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import com.whereslist.api.address.entity.Address;
import com.whereslist.api.addressLine.entity.AddressLine;
import com.whereslist.api.alias.entity.Alias;
import com.whereslist.api.category.entity.Category;
import com.whereslist.api.city.entity.City;
import com.whereslist.api.district.entity.District;
import com.whereslist.api.placeOwner.entity.PlaceOwner;
import com.whereslist.api.service.entity.Service;
import com.whereslist.api.shared.exception.*;
import com.whereslist.api.shared.model.Information;
import com.whereslist.api.shared.model.PhoneNumber;
import com.whereslist.api.timezone.entity.TimeZone;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.validator.constraints.Length;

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
@Table(indexes = @Index(name = "idx_name", columnList = "name"), name = "places")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public final class Place {

    /**
     * The unique identifier of the place.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(cascade = CascadeType.PERSIST, optional = false)
    @JsonIgnore
    private PlaceOwner placeOwner;

    /**
     * The alias of the place.
     */
    @OneToOne(cascade = CascadeType.ALL)
    private Alias alias;

    /**
     * The name of the place.
     */
    @Column(length = 60, nullable = false)
    @Length(min = 1, max = 60)
    @NotBlank(message = "The name cannot be blank")
    private String name;

    /**
     * (Optional) The photo of the place.
     */
    @Column(name = "photo_url")
    private String photoUrl;

    /**
     * (Optional) The optional description of the place.
     */
    @Column(length = 120)
    @Length(max = 120)
    private String description;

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
    // @Valid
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