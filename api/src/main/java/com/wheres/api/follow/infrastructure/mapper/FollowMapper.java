package com.wheres.api.follow.infrastructure.mapper;

import com.wheres.api.follow.domain.entity.Follow;
import com.wheres.api.follow.infrastructure.persistence.FollowEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FollowMapper {

    Follow toDomain(FollowEntity entity);

    FollowEntity toEntity(Follow domain);

}
