package com.wheres.api.event.infrastructure.mapper;

import com.wheres.api.event.domain.entity.ScheduleItem;
import com.wheres.api.event.infrastructure.persistence.ScheduleItemEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ScheduleItemMapper {
    ScheduleItem toDomain(ScheduleItemEntity entity);
    ScheduleItemEntity toEntity(ScheduleItem scheduleItem);
}
