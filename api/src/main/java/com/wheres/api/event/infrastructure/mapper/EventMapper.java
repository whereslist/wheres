package com.wheres.api.event.infrastructure.mapper;

import com.wheres.api.alias.infrastructure.mapper.AliasMapper;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.infrastructure.persistence.EventEntity;
import com.wheres.api.place.infrastructure.mapper.PlaceMapper;
import com.wheres.api.shared.feature.infrastructure.mapper.ProfileMapper;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * MapStruct mapper for Event entity.
 */
@Mapper(
        componentModel = "spring",
        uses = {
                ProfileMapper.class,
                AliasMapper.class,
                PlaceMapper.class
        }
)
public interface EventMapper {

    @Mapping(source = "aliasEntity", target = "alias")
    @Mapping(source = "placeEntity", target = "place")
    Event toDomain(EventEntity entity);

    @InheritInverseConfiguration
    EventEntity toEntity(Event event);
}
