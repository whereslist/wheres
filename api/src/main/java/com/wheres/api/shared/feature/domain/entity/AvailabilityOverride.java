package com.wheres.api.shared.feature.domain.entity;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

/**
 * A date-specific exception to the recurring weekly schedule.
 * <p>
 * - available=false, times=null → entire day blocked
 * - available=true,  startTime/endTime set → custom window for that date
 * <p>
 * Overrides take precedence over rules for the matching date.
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
public class AvailabilityOverride {

    private UUID id;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private boolean available;
}
