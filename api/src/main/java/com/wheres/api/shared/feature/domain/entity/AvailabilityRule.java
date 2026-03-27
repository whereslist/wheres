package com.wheres.api.shared.feature.domain.entity;

import lombok.*;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.UUID;

/**
 * A recurring weekly time block — e.g. "Mondays 09:00–12:00".
 * Multiple rules per day are allowed (morning + afternoon gaps, etc.).
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
public class AvailabilityRule {

    private UUID id;
    private DayOfWeek dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;
}
