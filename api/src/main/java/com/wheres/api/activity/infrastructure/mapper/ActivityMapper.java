package com.wheres.api.activity.infrastructure.mapper;

import com.wheres.api.activity.domain.entity.Activity;
import com.wheres.api.activity.domain.entity.ActivityParticipant;
import com.wheres.api.activity.domain.entity.ActivitySchedule;
import com.wheres.api.activity.infrastructure.persistence.ActivityEntity;
import com.wheres.api.activity.infrastructure.persistence.ActivityParticipantEntity;
import com.wheres.api.activity.infrastructure.persistence.ActivityScheduleEntity;
import com.wheres.api.address.infrastructure.mapper.AddressMapper;
import com.wheres.api.alias.infrastructure.mapper.AliasMapper;
import com.wheres.api.category.infrastructure.mapper.CategoryMapper;
import com.wheres.api.place.infrastructure.mapper.PlaceMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {PlaceMapper.class, AliasMapper.class, CategoryMapper.class, AddressMapper.class})
public interface ActivityMapper {

    @Mapping(source = "placeEntity", target = "place")
    @Mapping(source = "addressEntity", target = "address")
    @Mapping(source = "ownerAlias", target = "ownerAlias")
    @Mapping(source = "categoryEntity", target = "category")
    Activity toDomain(ActivityEntity entity);

    @Mapping(source = "place", target = "placeEntity")
    @Mapping(source = "address", target = "addressEntity")
    @Mapping(source = "ownerAlias", target = "ownerAlias")
    @Mapping(source = "category", target = "categoryEntity")
    ActivityEntity toEntity(Activity domain);

    @Mapping(target = "activity", ignore = true)
    ActivityScheduleEntity toScheduleEntity(ActivitySchedule domain);

    ActivitySchedule toScheduleDomain(ActivityScheduleEntity entity);

    ActivityParticipantEntity toParticipantEntity(ActivityParticipant domain);

    ActivityParticipant toParticipantDomain(ActivityParticipantEntity entity);
}
