package com.wheres.api.agenda.infrastructure.mapper;

import com.wheres.api.agenda.domain.entity.AgendaItem;
import com.wheres.api.agenda.infrastructure.persistence.AgendaItemEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AgendaItemMapper {
    AgendaItem toDomain(AgendaItemEntity entity);

    AgendaItemEntity toEntity(AgendaItem domain);
}
