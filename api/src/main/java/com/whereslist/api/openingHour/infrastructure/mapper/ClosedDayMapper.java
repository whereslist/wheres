package com.whereslist.api.openingHour.infrastructure.mapper;

import com.whereslist.api.openingHour.application.dto.ClosedDayRequestDTO;
import com.whereslist.api.openingHour.domain.entity.ClosedDay;
import com.whereslist.api.openingHour.infrastructure.persistence.ClosedDayEntity;
import org.springframework.stereotype.Component;

@Component
public class ClosedDayMapper {

    public static ClosedDay toDomain(ClosedDayRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        if (dto.dayOfWeek() < 0 || dto.dayOfWeek() > 8) {
            return null;
        }
        var closedDay = new ClosedDay();
        closedDay.setDayOfWeek(dto.dayOfWeek());
        return closedDay;
    }

    public static ClosedDay toDomain(ClosedDayEntity entity) {
        if (entity == null) {
            return null;
        }
        var closedDay = new ClosedDay();
        if (entity.getDayOfWeek() >= 0 && entity.getDayOfWeek() <= 8) {
            closedDay.setDayOfWeek(entity.getDayOfWeek());
        }
        return closedDay;
    }

    public static ClosedDayEntity toEntity(ClosedDay closedDay) {
        if (closedDay == null) {
            return null;
        }
        var entity = new ClosedDayEntity();
        if (closedDay.getDayOfWeek() >= 0 && closedDay.getDayOfWeek() <= 8) {
            entity.setDayOfWeek(closedDay.getDayOfWeek());
        }
        return entity;
    }

}
