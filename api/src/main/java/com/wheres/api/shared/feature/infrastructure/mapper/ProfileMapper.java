package com.wheres.api.shared.feature.infrastructure.mapper;

import com.wheres.api.shared.feature.domain.entity.Profile;
import com.wheres.api.shared.feature.infrastructure.persistence.ProfileEmbeddable;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProfileMapper {

    Profile toDomain(ProfileEmbeddable profile);

    ProfileEmbeddable toEntity(Profile profile);
}
