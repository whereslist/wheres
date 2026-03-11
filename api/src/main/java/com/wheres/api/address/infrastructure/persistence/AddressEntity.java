package com.wheres.api.address.infrastructure.persistence;

import com.wheres.api.country.infrastructure.persistence.CountryEntity;
import com.wheres.api.region.infrastructure.persistence.RegionEntity;
import com.wheres.api.street.infrastructure.persistence.StreetEntity;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import lombok.*;
import org.hibernate.validator.constraints.Length;

import java.math.BigDecimal;

/**
 * Individual residential or business addresses.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "addresses", indexes = {
        @Index(name = "idx_address_coords", columnList = "latitude, longitude")
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class AddressEntity {

    /**
     * The unique identifier of the address.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The country of the address.
     */
    @JoinColumn(name = "country_code", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private CountryEntity countryEntity;

    /**
     * The latitude of the address.
     */
    @Column(precision = 9, scale = 6, nullable = false)
    private BigDecimal latitude;

    /**
     * The longitude of the address.
     */
    @Column(precision = 9, scale = 6, nullable = false)
    private BigDecimal longitude;

    /**
     * (Optional) The street, with name, locality, postal code.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "street_id")
    @Valid
    private StreetEntity streetEntity;

    /**
     * (Optional) The region of the address.
     */
    @JoinColumn(name = "region_code")
    @ManyToOne(fetch = FetchType.LAZY)
    private RegionEntity regionEntity;

    /**
     * Human-friendly address shown to users.
     */
    private String displayAddress;

    /**
     * Canonical geocoded address from Mapbox, e.g. "123 Main St, Springfield, IL 62701, USA".
     */
    private String formattedAddress;

    /**
     * (Optional) The number of the address.
     */
    @Column(length = 5)
    @Length(max = 5)
    private String number;

    /**
     * (Optional) The number of the unit. For example, if it is an apartment in a building, it
     * would be the apartment number.
     */
    @Column(length = 5)
    @Length(max = 5)
    private String unitNumber;

}
