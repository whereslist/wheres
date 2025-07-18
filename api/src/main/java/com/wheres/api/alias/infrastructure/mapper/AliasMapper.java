package com.wheres.api.alias.infrastructure.mapper;

import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.infrastructure.persistence.AliasEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AliasMapper {

    AliasEntity toEntity(Alias alias);

    Alias toDomain(AliasEntity entity);
}