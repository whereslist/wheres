package com.whereslist.api.shared.model;

import com.whereslist.api.closedDays.entity.WeeklyClosedDays;
import com.whereslist.api.openingHour.entity.WeeklyOpeningHours;
import jakarta.persistence.Embeddable;
import jakarta.validation.Valid;
import lombok.*;

import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Represents the information of the resource.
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
public final class Information {

    /**
     * (Optional) The opening hours of the resource.
     */
    @Valid
    private WeeklyOpeningHours weeklyOpeningHours = new WeeklyOpeningHours();

    /**
     * (Optional) The closed days of the resource.
     */
    @Valid
    private WeeklyClosedDays weeklyClosedDays = new WeeklyClosedDays();

    public boolean isOpen(String timeZone) {

        var nowInPlaceTimezone = ZonedDateTime.now(ZoneId.of(timeZone));
        var dayOfWeek = nowInPlaceTimezone.getDayOfWeek();
        var adjustedDayOfWeek = (dayOfWeek.getValue() % 7) + 1;

        var isClosedToday = this.weeklyClosedDays.getClosedDays().stream()
                .anyMatch(closedDay -> closedDay.getDayOfWeek() == adjustedDayOfWeek);

        if (isClosedToday) {
            return false;
        }

        var openingHoursForToday = this.weeklyOpeningHours.getOpeningHours().stream()
                .filter(openingHour -> openingHour.getDayOfWeek() == adjustedDayOfWeek)
                .toList();
        var nowLocalTime = nowInPlaceTimezone.toLocalTime();

        for (var openingHour : openingHoursForToday) {
            var openingTime = openingHour.getOpeningTime();
            var closingTime = openingHour.getClosingTime();
            if (nowLocalTime.isAfter(openingTime) && nowLocalTime.isBefore(closingTime)) {
                return true;
            }
        }
        return false;
    }
}
