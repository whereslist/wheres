package com.wheres.api.region.infrastructure.persistence;

import com.wheres.api.country.infrastructure.persistence.CountryEntity;
import com.wheres.api.text.infrastructure.persistence.TextEntity;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.validator.constraints.Length;

import java.util.UUID;

/**
 * The region where a resource is located.
 * Top-level subnational administrative features, such as states in the United States or provinces in Canada or China.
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
@EqualsAndHashCode(of = "id")
@ToString(of = {"id"})
public class RegionEntity {

    /**
     * The unique identifier of the region.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    @Column(length = 120, nullable = false)
    @NotBlank(message = "The region name cannot be empty")
    private String name;

    /**
     * The region code e.g. "CA" is the code for California.
     */
    @Column(length = 4, nullable = false)
    @Length(min = 1, max = 4)
    @NotBlank(message = "The region code cannot be empty")
    String regionCode;

    /**
     * The country of the region.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "country_id", nullable = false)
    @NotNull(message = "The country cannot be null")
    @Valid
    private CountryEntity countryEntity;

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