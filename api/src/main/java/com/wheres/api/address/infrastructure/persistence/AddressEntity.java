package com.wheres.api.address.infrastructure.persistence;

import com.wheres.api.street.infrastructure.persistence.StreetEntity;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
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
     * The street, with name, locality, postal code.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "street_id", nullable = false)
    @NotNull(message = "The street cannot be null")
    @Valid
    private StreetEntity streetEntity;

    /**
     * The latitude of the address.
     */
    @Column(nullable = false, precision = 9, scale = 6)
    private BigDecimal latitude;

    /**
     * The longitude of the address.
     */
    @Column(nullable = false, precision = 9, scale = 6)
    private BigDecimal longitude;

    /**
     * The full formatted address, e.g., "123 Main St, Springfield, IL 62701, USA".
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
