package com.wheres.api.region.infrastructure.persistence;

import com.wheres.api.country.infrastructure.persistence.CountryEntity;
import com.wheres.api.text.infrastructure.persistence.TextEntity;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * The region where a resource is located.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "regions")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id"})
public class RegionEntity {

    /**
     * The unique identifier of the region.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int initialPostalCodeRange;

    private int finalPostalCodeRange;

    /**
     * The text.
     */
    @OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true, optional = false)
    @JoinColumn(name = "text_id", nullable = false)
    @Valid
    private TextEntity textEntity;

    /**
     * The country of the region.
     */
    @ManyToOne(optional = false)
    @JoinColumn(name = "country_id", nullable = false)
    @NotNull(message = "The country cannot be null")
    @Valid
    private CountryEntity countryEntity;
}