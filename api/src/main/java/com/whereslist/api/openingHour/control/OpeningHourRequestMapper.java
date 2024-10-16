package com.whereslist.api.openingHour.control;

import com.whereslist.api.openingHour.boundary.OpeningHourRequestDTO;
import com.whereslist.api.openingHour.entity.OpeningHour;
import org.springframework.stereotype.Component;

import java.util.List;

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

        if (openingHourRequestDTO.dayOfWeek() > 0 && openingHourRequestDTO.dayOfWeek() < 8) {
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
