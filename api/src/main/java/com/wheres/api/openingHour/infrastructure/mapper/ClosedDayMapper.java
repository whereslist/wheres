package com.wheres.api.openingHour.infrastructure.mapper;

import com.wheres.api.openingHour.domain.entity.ClosedDay;
import com.wheres.api.openingHour.infrastructure.persistence.ClosedDayEmbeddable;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ClosedDayMapper {
    ClosedDay toDomain(ClosedDayEmbeddable embeddable);

    ClosedDayEmbeddable toEntity(ClosedDay domain);
}