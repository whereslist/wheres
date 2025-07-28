package com.wheres.api.timezone.infrastructure.mapper;

import com.wheres.api.timezone.domain.entity.TimeZone;
import com.wheres.api.timezone.infrastructure.persistence.TimeZoneEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TimeZoneMapper {

    TimeZone toDomain(TimeZoneEntity timeZoneEntity);

    TimeZoneEntity toEntity(TimeZone timeZone);
}
