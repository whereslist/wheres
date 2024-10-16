package com.whereslist.api.openingHour.entity;

import com.whereslist.api.shared.exception.ArgumentNullException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Embeddable;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;

import java.time.LocalTime;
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
public final class WeeklyOpeningHours {

    /**
     * (Optional) The list of opening hours of a resource.
     */
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<OpeningHour> openingHours = new ArrayList<>();

    /**
     * Constructs an empty Schedule with no opening hours.
     */
    public WeeklyOpeningHours() {
    }

    /**
     * Constructs a WeeklyOpeningHours with the provided list of opening hours.
     *
     * @param openingHours The list of opening hours for the schedule.
     */
    public WeeklyOpeningHours(List<OpeningHour> openingHours) {
        this.openingHours = openingHours;
    }

    public List<OpeningHour> getOpeningHours() {
        return openingHours;
    }

    public void setOpeningHours(List<OpeningHour> openingHours) {
        this.openingHours = openingHours;
    }

    /**
     * Adds the opening hours for a specific day of the week.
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
    public void addOpeningHours(int dayOfWeek, OpeningHour openingHour) {
        if (dayOfWeek <= 0) {
            throw new IllegalArgumentException("The day of the week cannot be less or equals 0.");
        }
        if (openingHour == null) {
            throw new ArgumentNullException("Opening hour");
        }
        if (this.openingHours == null) {
            this.openingHours = new ArrayList<>();
        }
        LocalTime newOpeningTime = openingHour.getOpeningTime();
        LocalTime newClosingTime = openingHour.getClosingTime();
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
        for (OpeningHour currentOpeningHour : this.openingHours) {

            if (currentOpeningHour.getDayOfWeek() == dayOfWeek) {

                LocalTime openingTime = currentOpeningHour.getOpeningTime();
                LocalTime closingTime = currentOpeningHour.getClosingTime();

                /**
                 * E.g. Opening time = 08:00 == Opening time added = 08:00 and/or Closing time =
                 * 12:00 == Closing time add == 12:00.
                 */
                if ((newOpeningTime == openingTime) || (newClosingTime == closingTime)) {
                    throw new IllegalArgumentException(
                            "The opening time or closing time entered cannot be equals the existing opening or closing times.");
                }
                /**
                 * E.g. Opening time = 08:00 < Opening time added = 10:00 < Closing time =
                 * 12:00.
                 */
                if (newOpeningTime.isAfter(openingTime) && newOpeningTime.isBefore(closingTime)) {
                    throw new IllegalArgumentException(
                            "The opening time entered cannot be between the existing opening and closing times.");
                }
                /**
                 * E.g. Opening time = 8:00 < Closing time added = 10:00 < Closing time = 12:00
                 */
                if (newClosingTime.isAfter(openingTime) && newClosingTime.isBefore(closingTime)) {
                    throw new IllegalArgumentException(
                            "The closing time entered cannot be between the existing opening and closing times.");
                }
                /**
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
     * Removes the opening hours for a specific day of the week.
     *
     * @param dayOfWeek the day of the week for the opening hours to remove.
     * @throws IllegalArgumentException if the day of the week is less or equals 0.
     * @throws ArgumentNullException    if the day of the week is null or if opening
     *                                  hour is null.
     */
    public void removeOpeningHours(int dayOfWeek, OpeningHour openingHour) {
        if (dayOfWeek <= 0) {
            throw new IllegalArgumentException("The day of the week cannot be less or equals 0.");
        }
        if (openingHour == null) {
            throw new ArgumentNullException("Opening hour");
        }
        if (this.openingHours == null) {
            return;
        }
        this.openingHours.removeIf(currentOpeningHour -> currentOpeningHour.getDayOfWeek() == dayOfWeek
                && currentOpeningHour.getOpeningTime().equals(openingHour.getOpeningTime())
                && currentOpeningHour.getClosingTime().equals(openingHour.getClosingTime()));
    }

}
