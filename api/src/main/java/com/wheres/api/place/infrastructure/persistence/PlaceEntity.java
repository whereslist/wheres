package com.wheres.api.place.infrastructure.persistence;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import com.wheres.api.address.infrastructure.persistence.AddressEntity;
import com.wheres.api.alias.infrastructure.persistence.AliasEntity;
import com.wheres.api.category.infrastructure.persistence.CategoryEntity;
import com.wheres.api.openingHour.infrastructure.persistence.WeeklyOpeningHoursEmbeddable;
import com.wheres.api.placeOwner.infrastructure.persistence.PlaceOwnerEntity;
import com.wheres.api.shared.feature.infrastructure.persistence.PhoneNumberEmbeddable;
import com.wheres.api.shared.feature.infrastructure.persistence.ProfileEmbeddable;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;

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
@EqualsAndHashCode(of = {"id"})
@ToString(of = {"id"})
public class PlaceEntity implements Serializable {

    /**
     * The serial version UID.
     */
    @Serial
    private static final long serialVersionUID = -8713574154798481798L;

    /**
     * The unique identifier of the entity.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The profile of the entity.
     * It contains the name, description, photo URL.
     */
    @Embedded
    @Valid
    private ProfileEmbeddable profile = new ProfileEmbeddable();

    /**
     * The alias of the entity.
     */
    @OneToOne(cascade = CascadeType.ALL, optional = false)
    @NotNull(message = "The alias cannot be null")
    @JoinColumn(name = "alias_id", referencedColumnName = "id")
    private AliasEntity aliasEntity;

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
    private PhoneNumberEmbeddable phoneNumber = new PhoneNumberEmbeddable();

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
            @AttributeOverride(
                    name = "closedDayEntities",
                    column = @Column(name = "placeId"))
    })
    @Embedded
    @Valid
    private WeeklyOpeningHoursEmbeddable weeklyOpeningHours = new WeeklyOpeningHoursEmbeddable();

    /**
     * The filter of the place, such as status of functioning.
     */
    @Embedded
    @Valid
    @JsonUnwrapped
    private PlaceFilterEmbeddable placeFilter = new PlaceFilterEmbeddable();

}