package com.wheres.api.city.infrastructure.persistence;

import com.wheres.api.region.infrastructure.persistence.RegionEntity;
import com.wheres.api.timeZone.infrastructure.persistence.TimeZoneEntity;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.validator.constraints.Length;

/**
 * The city where a resource is located.
 * Typically, these are cities, villages, municipalities, etc. They’re usually features used in postal addressing
 * and are suitable for display in ambient end-user applications where current-location context is needed
 * (for example, in weather displays).
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "cities")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id"})
public class CityEntity {

    /**
     * The unique identifier of the city.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The preferred name of the city.
     */
    @Column(length = 120, nullable = false)
    @Length(min = 1, max = 120)
    @NotBlank(message = "The name of the city cannot be blank")
    private String name;

    /**
     * The time zone of the city.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "timezone", nullable = false)
    @NotNull(message = "The time zone cannot be null")
    @Valid
    private TimeZoneEntity timeZoneEntity;

    /**
     * The region of the city.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "region_code", nullable = false)
    @NotNull(message = "The region cannot be null")
    @Valid
    private RegionEntity regionEntity;

}
