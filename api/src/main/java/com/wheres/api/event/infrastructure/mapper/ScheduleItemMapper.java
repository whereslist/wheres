package com.wheres.api.event.infrastructure.mapper;

import com.wheres.api.event.domain.entity.ScheduleItem;
import com.wheres.api.event.domain.entity.ScheduleParticipant;
import com.wheres.api.event.infrastructure.persistence.ScheduleItemEntity;
import com.wheres.api.event.infrastructure.persistence.ScheduleItemParticipantEmbeddable;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ScheduleItemMapper {
    ScheduleItem toDomain(ScheduleItemEntity entity);
    ScheduleItemEntity toEntity(ScheduleItem scheduleItem);

    ScheduleParticipant toDomain(ScheduleItemParticipantEmbeddable embeddable);
    ScheduleItemParticipantEmbeddable toEmbeddable(ScheduleParticipant participant);
}
