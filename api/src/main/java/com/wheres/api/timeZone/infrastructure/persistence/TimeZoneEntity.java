package com.wheres.api.timeZone.infrastructure.persistence;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.hibernate.validator.constraints.Length;

import java.math.BigDecimal;

/**
 * Time zone information according to IANA TZDB.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "time_zones", indexes = {
        @Index(name = "idx_time_zones_coords", columnList = "latitude,longitude")
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "timeZone")
@ToString(of = {"timeZone", "coordinates"})
public class TimeZoneEntity {

    /**
     * The unique identifier of the time zone.
     */
    @Id
    @Column(name = "time_zone", length = 60, updatable = false, nullable = false, unique = true)
    @Length(min = 1, max = 60)
    @NotBlank(message = "The time zone cannot be empty")
    private String timeZone;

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
     * The coordinates of the time zone, according to IANA TZDB (ISO 6709).
     */
    @Column(length = 30, nullable = false)
    @NotBlank(message = "The coordinates cannot be empty")
    private String coordinates;
}