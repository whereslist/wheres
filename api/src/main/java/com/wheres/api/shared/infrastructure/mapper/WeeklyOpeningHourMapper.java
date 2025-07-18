package com.wheres.api.shared.infrastructure.mapper;

import com.wheres.api.openingHour.infrastructure.mapper.ClosedDayMapper;
import com.wheres.api.openingHour.infrastructure.mapper.OpeningHourMapper;
import com.wheres.api.openingHour.infrastructure.persistence.WeeklyOpeningHoursEntity;
import com.wheres.api.shared.domain.entity.WeeklyOpeningHours;
import org.springframework.stereotype.Component;

@Component
public class WeeklyOpeningHourMapper {

    public static WeeklyOpeningHours toDomain(WeeklyOpeningHoursEntity weeklyOpeningHoursEntity) {
        if (weeklyOpeningHoursEntity == null) {
            return null;
        }
        var weeklyOpeningHour = new WeeklyOpeningHours();
        if (weeklyOpeningHoursEntity.getOpeningHourEntities() != null) {
            weeklyOpeningHour.setOpeningHours(
                    weeklyOpeningHoursEntity
                            .getOpeningHourEntities()
                            .stream()
                            .map(OpeningHourMapper::toDomain)
                            .toList()
            );
        }
        if (weeklyOpeningHoursEntity.getClosedDayEntities() != null) {
            weeklyOpeningHour.setClosedDays(
                    weeklyOpeningHoursEntity
                            .getClosedDayEntities()
                            .stream()
                            .map(ClosedDayMapper::toDomain)
                            .toList()
            );
        }
        return weeklyOpeningHour;
    }

    public static WeeklyOpeningHoursEntity toEntity(WeeklyOpeningHours weeklyOpeningHours) {
        if (weeklyOpeningHours == null) {
            return null;
        }
        var weeklyOpeningHoursEntity = new WeeklyOpeningHoursEntity();
        if (weeklyOpeningHours.getOpeningHours() != null) {
            weeklyOpeningHoursEntity.setOpeningHourEntities(
                    weeklyOpeningHours
                            .getOpeningHours()
                            .stream()
                            .map(OpeningHourMapper::toEntity)
                            .toList()
            );
        }
        if (weeklyOpeningHours.getClosedDays() != null) {
            weeklyOpeningHoursEntity.setClosedDayEntities(
                    weeklyOpeningHours
                            .getClosedDays()
                            .stream()
                            .map(ClosedDayMapper::toEntity)
                            .toList()
            );
        }
        return weeklyOpeningHoursEntity;
    }
}
