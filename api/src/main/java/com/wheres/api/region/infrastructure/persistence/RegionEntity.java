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
     * The region code e.g. "SP" is the code for São Paulo or "CA" is the code for California.
     */
    @Column(length = 4, nullable = false)
    @Length(min = 1, max = 4)
    @NotBlank(message = "The region code cannot be empty")
    String regionCode;

    /**
     * (Optional) The full region code .e.g. "NYC" is the code for New York City.
     */
    @Column(length = 7, nullable = false)
    @Length(min = 1, max = 7)
    String regionFullCode;

    /**
     * The country of the region.
     */
    @ManyToOne(optional = false)
    @JoinColumn(name = "country_id", nullable = false)
    @NotNull(message = "The country cannot be null")
    @Valid
    private CountryEntity countryEntity;

}