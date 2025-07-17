package com.whereslist.api.openingHour.infrastructure.mapper;

import com.whereslist.api.openingHour.application.dto.OpeningHourRequestDTO;
import com.whereslist.api.openingHour.domain.entity.OpeningHour;
import com.whereslist.api.openingHour.infrastructure.persistence.OpeningHourEntity;
import org.springframework.stereotype.Component;

@Component
public class OpeningHourMapper {

    public static OpeningHour toDomain(OpeningHourRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        var openingHour = new OpeningHour();
        if (dto.dayOfWeek() > 0 && dto.dayOfWeek() < 8) {
            openingHour.setDayOfWeek(dto.dayOfWeek());
        }
        if (dto.openingTime() != null) {
            openingHour.setOpeningTime(dto.openingTime());
        }
        if (dto.closingTime() != null) {
            openingHour.setClosingTime(dto.closingTime());
        }
        return openingHour;
    }

    public static OpeningHour toDomain(OpeningHourEntity entity) {
        if (entity == null) {
            return null;
        }
        var openingHour = new OpeningHour();
        if (entity.getId() != null) {
            openingHour.setId(entity.getId());
        }
        if (entity.getDayOfWeek() > 0 && entity.getDayOfWeek() < 8) {
            openingHour.setDayOfWeek(entity.getDayOfWeek());
        }
        if (entity.getOpeningTime() != null) {
            openingHour.setOpeningTime(entity.getOpeningTime());
        }
        if (entity.getClosingTime() != null) {
            openingHour.setClosingTime(entity.getClosingTime());
        }
        return openingHour;
    }

    public static OpeningHourEntity toEntity(OpeningHour openingHour) {
        if (openingHour == null) {
            return null;
        }
        var openingHourEntity = new OpeningHourEntity();
        if (openingHour.getId() != null) {
            openingHourEntity.setId(openingHour.getId());
        }
        if (openingHour.getDayOfWeek() > 0 && openingHour.getDayOfWeek() < 8) {
            openingHourEntity.setDayOfWeek(openingHour.getDayOfWeek());
        }
        if (openingHour.getOpeningTime() != null) {
            openingHourEntity.setOpeningTime(openingHour.getOpeningTime());
        }
        if (openingHour.getClosingTime() != null) {
            openingHourEntity.setClosingTime(openingHour.getClosingTime());
        }
        return openingHourEntity;
    }

}
