package com.wheres.api.openingHour.domain.entity;

import com.wheres.api.shared.exception.ArgumentNullException;
import com.wheres.api.shared.exception.ElementAlreadyPresentException;
import lombok.*;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
@ToString
public class WeeklyOpeningHours {
    private List<OpeningHour> openingHours = new ArrayList<>();
    private List<ClosedDay> closedDays = new ArrayList<>();

    /**
     * Groups the opening hours by day of the week.
     *
     * @return a map where the key is the day of the week (1-7) and the value is a list of opening hours
     */
    public Map<Integer, List<OpeningHour>> groupByDay() {
        Set<Integer> closedDaysSet = closedDays != null
                ? closedDays
                .stream()
                .map(ClosedDay::getDayOfWeek)
                .collect(Collectors.toSet())
                : Collections.emptySet();

        Map<Integer, List<OpeningHour>> result = new HashMap<>();
        if (openingHours != null) {
            for (var hour : openingHours) {
                int day = hour.getDayOfWeek();
                if (!closedDaysSet.contains(day)) {
                    result.computeIfAbsent(day, k -> new ArrayList<>()).add(hour);
                }
            }
        }
        return result;
    }

    /**
     * Checks if the resource is open at the current time in the given time zone.
     *
     * @param timeZone the time zone to check the opening hours.
     * @return true if the resource is open, false otherwise.
     */
    public boolean isOpen(String timeZone) {
        var nowInPlaceTimezone = ZonedDateTime.now(
                ZoneId.of(timeZone)
        );
        var dayOfWeek = nowInPlaceTimezone.getDayOfWeek();
        var adjustedDayOfWeek = (dayOfWeek.getValue() % 7) + 1;
        var isClosedToday = this.closedDays
                .stream()
                .anyMatch(closedDay -> closedDay.getDayOfWeek() == adjustedDayOfWeek);
        if (isClosedToday) {
            return false;
        }
        var openingHoursForToday = this.openingHours
                .stream()
                .filter(openingHour -> openingHour.getDayOfWeek() == adjustedDayOfWeek)
                .toList();
        var nowLocalTime = nowInPlaceTimezone.toLocalTime();
        for (var openingHour : openingHoursForToday) {
            var openingTime = openingHour.getOpeningTime();
            var closingTime = openingHour.getClosingTime();
            // Use !isBefore to include the exact opening time (14:00 should be considered open)
            // Use isBefore for closing time (17:00 should be considered closed)
            boolean isAfterOrAtOpening = !nowLocalTime.isBefore(openingTime);
            boolean isBeforeClosing = nowLocalTime.isBefore(closingTime);
            if (isAfterOrAtOpening && isBeforeClosing) {
                return true;
            }
        }
        return false;
    }

    /**
     * Adds the opening hour for a specific day of the week.
     *
     * @param dayOfWeek   the day of the week for the opening hours.
     * @param openingHour the opening and closing time for the day of the week.
     * @throws ArgumentNullException    if the day of the week or opening hour is
     *                                  null. If the opening or closing time is
     *                                  null.
     * @throws IllegalArgumentException if the day of the week is less or equals 0.
     *                                  If the closing time is earlier than the
     *                                  opening time or if the closing time is
     *                                  earlier than the opening time of the
     *                                  previous opening hours. If the opening time
     *                                  is equals the opening time added and/or the
     *                                  closing time is equals the closing time
     *                                  added.
     */
    public void addOpeningHour(int dayOfWeek, OpeningHour openingHour) {
        if (dayOfWeek <= 0) {
            throw new IllegalArgumentException("The day of the week cannot be less or equals 0.");
        }
        if (openingHour == null) {
            throw new ArgumentNullException("Opening hour");
        }
        if (this.openingHours == null) {
            this.openingHours = new ArrayList<>();
        }
        var newOpeningTime = openingHour.getOpeningTime();
        var newClosingTime = openingHour.getClosingTime();
        if (newOpeningTime == null) {
            throw new ArgumentNullException("Opening time");
        }
        if (newClosingTime == null) {
            throw new ArgumentNullException("Closing time");
        }
        if (newOpeningTime.equals(newClosingTime)) {
            throw new IllegalArgumentException("The entered opening time cannot be equal to the entered closing time.");
        }
        if (newOpeningTime.isAfter(newClosingTime)) {
            throw new IllegalArgumentException("Opening time cannot be later than closing hours.");
        }
        for (var currentOpeningHour : this.openingHours) {
            if (currentOpeningHour.getDayOfWeek() == dayOfWeek) {
                var openingTime = currentOpeningHour.getOpeningTime();
                var closingTime = currentOpeningHour.getClosingTime();

                /*
                 * E.g. Opening time = 08:00 == Opening time added = 08:00 and/or Closing time =
                 * 12:00 == Closing time add == 12:00.
                 */
                if ((newOpeningTime == openingTime) || (newClosingTime == closingTime)) {
                    throw new IllegalArgumentException(
                            "The opening time or closing time entered cannot be equals the existing opening or closing times.");
                }
                /*
                 * E.g. Opening time = 08:00 < Opening time added = 10:00 < Closing time =
                 * 12:00.
                 */
                if (newOpeningTime.isAfter(openingTime) && newOpeningTime.isBefore(closingTime)) {
                    throw new IllegalArgumentException(
                            "The opening time entered cannot be between the existing opening and closing times.");
                }
                /*
                 * E.g. Opening time = 8:00 < Closing time added = 10:00 < Closing time = 12:00
                 */
                if (newClosingTime.isAfter(openingTime) && newClosingTime.isBefore(closingTime)) {
                    throw new IllegalArgumentException(
                            "The closing time entered cannot be between the existing opening and closing times.");
                }
                /*
                 * E.g. Opening time added = 6:00 < Opening Time = 08:00 < Closing time = 12:00
                 * < Closing time added = 13:00
                 */
                if (newClosingTime.isAfter(closingTime) && newOpeningTime.isBefore(openingTime)) {
                    throw new IllegalArgumentException(
                            "Opening and closing time must be before existing opening time or after existing closing time.");
                }
            }
        }
        this.openingHours.add(openingHour);
    }

    /**
     * Removes the opening hour for a specific day of the week.
     *
     * @param dayOfWeek the day of the week for the opening hours to remove.
     * @throws IllegalArgumentException if the day of the week is less or equals 0.
     * @throws ArgumentNullException    if the day of the week is null or if opening
     *                                  hour is null.
     */
    public void removeOpeningHour(int dayOfWeek, OpeningHour openingHour) {
        if (dayOfWeek <= 0) {
            throw new IllegalArgumentException("The day of the week cannot be less or equals 0.");
        }
        if (openingHour == null) {
            throw new ArgumentNullException("Opening hour");
        }
        if (this.openingHours == null) {
            return;
        }
        this.openingHours.removeIf(
                currentOpeningHour -> currentOpeningHour.getDayOfWeek() == dayOfWeek
                        && currentOpeningHour.getOpeningTime().equals(openingHour.getOpeningTime())
                        && currentOpeningHour.getClosingTime().equals(openingHour.getClosingTime())
        );
    }

    public void addClosedDay(ClosedDay closedDay) {
        if (closedDay == null) {
            throw new ArgumentNullException("Closed day");
        }
        if (this.closedDays == null) {
            this.closedDays = new ArrayList<>();
        }
        for (var existingclosedDay : this.closedDays) {
            if (existingclosedDay.getDayOfWeek() == closedDay.getDayOfWeek()) {
                throw new ElementAlreadyPresentException(closedDay.getDayOfWeek());
            }
        }
        this.closedDays.add(closedDay);
    }

    public void removeClosedDay(ClosedDay closedDay) {
        if (closedDay == null) {
            throw new ArgumentNullException("Closed day");
        }
        ClosedDay dayToRemove = null;
        for (var existingclosedDay : this.closedDays) {
            if (existingclosedDay.getDayOfWeek() == closedDay.getDayOfWeek()) {
                dayToRemove = existingclosedDay;
                break;
            }
        }
        if (dayToRemove != null) {
            this.closedDays.remove(dayToRemove);
        }
    }

}
