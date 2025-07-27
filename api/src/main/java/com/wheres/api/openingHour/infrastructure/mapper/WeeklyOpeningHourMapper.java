package com.wheres.api.openingHour.infrastructure.mapper;

import com.wheres.api.openingHour.domain.entity.WeeklyOpeningHours;
import com.wheres.api.openingHour.infrastructure.persistence.WeeklyOpeningHoursEmbeddable;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;


@Mapper(
        componentModel = "spring",
        uses = {
                OpeningHourMapper.class,
                ClosedDayMapper.class
        }
)
public interface WeeklyOpeningHourMapper {

    @Mapping(source = "openingHourEntities", target = "openingHours")
    WeeklyOpeningHours toDomain(WeeklyOpeningHoursEmbeddable embeddable);

    @Mapping(source = "openingHours", target = "openingHourEntities")
    WeeklyOpeningHoursEmbeddable toEntity(WeeklyOpeningHours domain);
}