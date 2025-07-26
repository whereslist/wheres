package com.wheres.api.openingHour.infrastructure.mapper;

import com.wheres.api.openingHour.domain.entity.OpeningHour;
import com.wheres.api.openingHour.infrastructure.persistence.OpeningHourEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OpeningHourMapper {
    OpeningHour toDomain(OpeningHourEntity entity);

    OpeningHourEntity toEntity(OpeningHour domain);
}
