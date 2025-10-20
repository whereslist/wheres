package com.wheres.api.postalCode.infrastructure.persistence;

import com.wheres.api.country.infrastructure.persistence.CountryEntity;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * Postal codes used in country-specific national addressing systems.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "postal_codes", uniqueConstraints = {@UniqueConstraint(columnNames = {"code", "country_id"})})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "code"})
public class PostalCodeEntity {

    /**
     * The unique identifier of the postal code.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The postal code.
     */
    @Column(nullable = false)
    @NotBlank(message = "The postal code cannot be blank")
    private String code;

    /**
     * The country of the postal code.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "country_id", nullable = false)
    @NotNull(message = "The country cannot be null")
    @Valid
    private CountryEntity countryEntity;

}
