package com.wheres.api.timeZone.infrastructure.mapper;

import com.wheres.api.timeZone.domain.entity.TimeZone;
import com.wheres.api.timeZone.infrastructure.persistence.TimeZoneEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TimeZoneMapper {

    TimeZone toDomain(TimeZoneEntity timeZoneEntity);

    TimeZoneEntity toEntity(TimeZone timeZone);
}
