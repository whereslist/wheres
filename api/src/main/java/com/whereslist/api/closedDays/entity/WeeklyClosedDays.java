package com.whereslist.api.closedDays.entity;

import com.whereslist.api.shared.exception.ArgumentNullException;
import com.whereslist.api.shared.exception.ElementAlreadyPresentException;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embeddable;
import jakarta.persistence.JoinColumn;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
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
public final class WeeklyClosedDays {

    /**
     * (Optional) The list of closed days of a resource.
     */
    @ElementCollection
    @CollectionTable(name = "places_closed_days", joinColumns = @JoinColumn(name = "placeId"))
    private List<ClosedDay> closedDays = new ArrayList<>();

    public void addClosedDay(ClosedDay closedDay) {
        if (closedDay == null) {
            throw new ArgumentNullException("Closed day");
        }
        if (this.closedDays == null) {
            this.closedDays = new ArrayList<>();
        }

        for (ClosedDay existingClosedDay : this.closedDays) {
            if (existingClosedDay.getDayOfWeek() == closedDay.getDayOfWeek()) {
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
        for (ClosedDay existingClosedDay : this.closedDays) {
            if (existingClosedDay.getDayOfWeek() == closedDay.getDayOfWeek()) {
                dayToRemove = existingClosedDay;
                break;
            }
        }

        if (dayToRemove != null) {
            this.closedDays.remove(dayToRemove);
        }
    }

}
