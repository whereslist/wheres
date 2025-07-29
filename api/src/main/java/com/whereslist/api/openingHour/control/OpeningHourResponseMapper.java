package com.whereslist.api.openingHour.control;

import com.whereslist.api.closedDays.entity.ClosedDay;
import com.whereslist.api.closedDays.entity.WeeklyClosedDays;
import com.whereslist.api.openingHour.boundary.OpeningHourResponseDTO;
import com.whereslist.api.openingHour.boundary.OpeningHoursByDayResponseDTO;
import com.whereslist.api.openingHour.entity.OpeningHour;
import com.whereslist.api.openingHour.entity.WeeklyOpeningHours;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class OpeningHourResponseMapper {

    public OpeningHoursByDayResponseDTO toDTO(WeeklyClosedDays closedDays, WeeklyOpeningHours openingHours) {

        Map<Integer, List<OpeningHourResponseDTO>> openingHoursByDay = new HashMap<>();

        Set<Integer> closedDaysSet = (closedDays != null)
                ? closedDays.getClosedDays().stream()
                .map(ClosedDay::getDayOfWeek)
                .collect(Collectors.toSet())
                : Collections.emptySet();

        if (openingHours != null) {
            for (OpeningHour hour : openingHours.getOpeningHours()) {
                int day = hour.getDayOfWeek();
                if (!closedDaysSet.contains(day)) {
                    openingHoursByDay
                            .computeIfAbsent(day, k -> new ArrayList<>())
                            .add(new OpeningHourResponseDTO(hour.getOpeningTime(), hour.getClosingTime()));
                }
            }
        }

        return new OpeningHoursByDayResponseDTO(openingHoursByDay);
    }
}
