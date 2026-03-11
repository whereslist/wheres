package com.wheres.api.event.infrastructure.mapper;

import com.wheres.api.address.infrastructure.mapper.AddressMapper;
import com.wheres.api.alias.infrastructure.mapper.AliasMapper;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.infrastructure.persistence.EventEntity;
import com.wheres.api.place.infrastructure.mapper.PlaceMapper;
import com.wheres.api.shared.feature.infrastructure.mapper.ProfileMapper;
import com.wheres.api.event.infrastructure.mapper.ScheduleItemMapper;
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
                PlaceMapper.class,
                AddressMapper.class
                        ,ScheduleItemMapper.class
        }
)
public interface EventMapper {

    @Mapping(source = "aliasEntity", target = "alias")
    @Mapping(source = "ownerAlias", target = "ownerAlias")
    @Mapping(source = "listedOnProfile", target = "listedOnProfile")
    @Mapping(source = "placeEntity", target = "place")
    @Mapping(source = "addressEntity", target = "address")
        @Mapping(source = "scheduleItems", target = "scheduleItems")
    Event toDomain(EventEntity entity);

    @InheritInverseConfiguration
    EventEntity toEntity(Event event);
}
