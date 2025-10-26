package com.wheres.api.region.infrastructure.persistence;

import com.wheres.api.country.infrastructure.persistence.CountryEntity;
import com.wheres.api.text.infrastructure.persistence.TextEntity;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.validator.constraints.Length;

/**
 * The region where a resource is located.
 * Top-level subnational administrative features, such as states in the United States or provinces in Canada or China.
 * See: ISO 3166-2 for more details.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "regions", indexes = {
        @Index(name = "idx_regions_name", columnList = "name"),
        @Index(name = "idx_regions_region_code", columnList = "region_code")
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "regionCode")
@ToString(of = {"regionCode", "name"})
public class RegionEntity {

    /**
     * The region code e.g. "CA" is the code for California.
     */
    @Id
    @Column(name = "region_code", length = 10, nullable = false, updatable = false, unique = true)
    @Length(min = 1, max = 10)
    @NotBlank(message = "The region code cannot be empty")
    String regionCode;

    /**
     * The preferred name of the region.
     */
    @Column(length = 120, nullable = false)
    @NotBlank(message = "The region name cannot be empty")
    private String name;

    /**
     * The country of the region.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "country_code", nullable = false)
    @NotNull(message = "The country cannot be null")
    @Valid
    private CountryEntity countryEntity;

    /**
     * The region code within the country e.g. "GO" for Goiás.
     */
    @Column(name = "region_short_code", length = 7, nullable = false)
    @Length(min = 1, max = 7)
    @NotBlank(message = "The region short code cannot be empty")
    private String regionShortCode;

    /**
     * (Optional) The text.
     */
    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "text_id")
    @Valid
    private TextEntity textEntity;

    /**
     * (Optional) The full region code .e.g. "NYC" is the code for New York City.
     */
    @Column(length = 7)
    @Length(min = 1, max = 7)
    String regionFullCode;

}