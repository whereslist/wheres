package com.wheres.api.openingHour.infrastructure.persistence;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the opening hours in the week for a resource. Contains a list of
 * opening hours for different days of the week.
 * Can be null.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Embeddable
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
@ToString
public final class WeeklyOpeningHoursEntity {
    /**
     * (Optional) The list of opening hours of a resource.
     */
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<OpeningHourEntity> openingHourEntities = new ArrayList<>();

    /**
     * (Optional) The list of closed days of a resource.
     */
    @ElementCollection
    private List<ClosedDayEntity> closedDayEntities = new ArrayList<>();
}
