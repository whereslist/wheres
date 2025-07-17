package com.whereslist.api.openingHour.infrastructure.persistence;

import com.whereslist.api.shared.validation.annotation.ValidDay;
import jakarta.persistence.Embeddable;
import lombok.*;

@Embeddable
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
@ToString
public final class ClosedDayEntity {
    /**
     * The day of the week.
     */
    @ValidDay
    private int dayOfWeek;
}
