package com.wheres.api.community.infrastructure.mapper;

import com.wheres.api.alias.infrastructure.mapper.AliasMapper;
import com.wheres.api.community.domain.entity.Community;
import com.wheres.api.community.infrastructure.persistence.CommunityEntity;
import com.wheres.api.shared.feature.infrastructure.mapper.ProfileMapper;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {ProfileMapper.class, AliasMapper.class})
public interface CommunityMapper {

    @Mapping(source = "aliasEntity", target = "alias")
    Community toDomain(CommunityEntity entity);

    @InheritInverseConfiguration
    @Mapping(source = "alias", target = "aliasEntity")
    CommunityEntity toEntity(Community community);
}
