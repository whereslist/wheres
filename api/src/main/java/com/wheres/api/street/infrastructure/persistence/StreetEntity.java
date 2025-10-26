package com.wheres.api.street.infrastructure.persistence;

import com.wheres.api.city.infrastructure.persistence.CityEntity;
import com.wheres.api.locality.infrastructure.persistence.LocalityEntity;
import com.wheres.api.neighborhood.infrastructure.persistence.NeighborhoodEntity;
import com.wheres.api.postalCode.infrastructure.persistence.PostalCodeEntity;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.validator.constraints.Length;

/**
 * The street, with name and number.
 * Street features which host one or more addresses.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "streets")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id"})
public class StreetEntity {

    /**
     * The unique identifier of the street.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The preferred name of the street, e.g., "4th", "de mayo".
     */
    @Column(length = 120, nullable = false)
    @Length(min = 1, max = 120)
    @NotBlank(message = "The name of the street cannot be blank")
    private String name;

    /**
     * The city of the locality.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "city_id", nullable = false)
    @NotNull(message = "The city cannot be null")
    @Valid
    private CityEntity cityEntity;

    /**
     * (Optional) The locality of the street.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "locality_id")
    @Valid
    private LocalityEntity localityEntity;

    /**
     * (Optional) The neighborhood of the street.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "neighborhood_id")
    @Valid
    private NeighborhoodEntity neighborhoodEntity;

    /**
     * (Optional) The postal code.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "postal_code_id")
    @Valid
    private PostalCodeEntity postalCodeEntity;

    /**
     * Indicates whether the street is revised or not. False by default.
     */
    @Column(columnDefinition = "boolean default false", nullable = false)
    private boolean revised = false;

}
