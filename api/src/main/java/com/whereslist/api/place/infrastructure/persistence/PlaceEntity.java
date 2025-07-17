package com.whereslist.api.place.infrastructure.persistence;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import com.whereslist.api.address.infrastructure.persistence.AddressEntity;
import com.whereslist.api.category.infrastructure.persistence.CategoryEntity;
import com.whereslist.api.openingHour.infrastructure.persistence.WeeklyOpeningHoursEntity;
import com.whereslist.api.placeOwner.infrastructure.persistence.PlaceOwnerEntity;
import com.whereslist.api.service.entity.EntityServices;
import com.whereslist.api.shared.infrastructure.persistence.BaseProfileEntity;
import com.whereslist.api.shared.infrastructure.persistence.PhoneNumberEntity;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.io.Serial;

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
public final class PlaceEntity extends BaseProfileEntity {

    /**
     * The serial version UID.
     */
    @Serial
    private static final long serialVersionUID = -8713574154798481798L;

    /**
     * The place owner of the place.
     */
    @ManyToOne(cascade = {
            CascadeType.MERGE,
            CascadeType.PERSIST
    }, optional = false)
    @JsonIgnore
    private PlaceOwnerEntity placeOwnerEntity;

    /**
     * (Optional) The address of the place.
     */
    @JoinColumn(name = "address_id")
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @Valid
    private AddressEntity addressEntity;

    /**
     * (Optional) The phone number of the place.
     */
    @Embedded
    private PhoneNumberEntity phoneNumberEntity = new PhoneNumberEntity();

    /**
     * The category of the place.
     */
    @JoinColumn(name = "category_id")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @NotNull(message = "The category cannot be null")
    @Valid
    private CategoryEntity categoryEntity;

    /**
     * The information of the place.
     */
    @AttributeOverrides({
            @AttributeOverride(name = "closedDayEntities", column = @Column(name = "placeId"))
    })
    @Embedded
    @Valid
    private WeeklyOpeningHoursEntity weeklyOpeningHoursEntity = new WeeklyOpeningHoursEntity();

    /**
     * The filter of the place, such as status of functioning.
     */
    @Embedded
    @Valid
    @JsonUnwrapped
    private PlaceFilterEntity placeFilterEntity = new PlaceFilterEntity();

    /**
     * (Optional) The services offered by the place.
     */
    @Embedded
    @Valid
    private EntityServices services = new EntityServices();

}