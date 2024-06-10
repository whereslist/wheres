package com.whereslist.api.openingHour;

import java.util.List;

import org.springframework.stereotype.Component;

@Component
public class OpeningHourRequestMapper {

    public List<OpeningHour> toOpeningHours(List<OpeningHourRequestDTO> openingHours) {
        if (openingHours == null) {
            return null;
        }

        return openingHours.stream().map(this::toOpeningHour).toList();
    }

    public OpeningHour toOpeningHour(OpeningHourRequestDTO openingHourRequestDTO) {

        if (openingHourRequestDTO == null) {
            return null;
        }

        OpeningHour openingHour = new OpeningHour();

        if (openingHourRequestDTO.dayOfWeek() > 0 && openingHourRequestDTO.dayOfWeek() > 8) {
            openingHour.setDayOfWeek(openingHourRequestDTO.dayOfWeek());
        }
        if (openingHourRequestDTO.openingTime() != null) {
            openingHour.setOpeningTime(openingHourRequestDTO.openingTime());
        }
        if (openingHourRequestDTO.closingTime() != null) {
            openingHour.setClosingTime(openingHourRequestDTO.closingTime());
        }

        return openingHour;
    }

}
