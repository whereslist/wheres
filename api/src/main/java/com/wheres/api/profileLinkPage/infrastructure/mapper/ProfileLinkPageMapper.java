package com.wheres.api.profileLinkPage.infrastructure.mapper;

import com.wheres.api.alias.infrastructure.mapper.AliasMapper;
import com.wheres.api.profileLinkPage.domain.entity.ProfileLinkPage;
import com.wheres.api.profileLinkPage.domain.entity.ProfileLinkPageItem;
import com.wheres.api.profileLinkPage.infrastructure.persistence.ProfileLinkPageEntity;
import com.wheres.api.profileLinkPage.infrastructure.persistence.ProfileLinkPageItemEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {AliasMapper.class})
public interface ProfileLinkPageMapper {

    @Mapping(source = "aliasEntity", target = "alias")
    ProfileLinkPage toDomain(ProfileLinkPageEntity entity);

    @Mapping(source = "alias", target = "aliasEntity")
    ProfileLinkPageEntity toEntity(ProfileLinkPage domain);

    @Mapping(target = "page", ignore = true)
    ProfileLinkPageItemEntity toEntity(ProfileLinkPageItem domain);

    ProfileLinkPageItem toDomain(ProfileLinkPageItemEntity entity);
}
