package com.wheres.api.locality.infrastructure.mapper;

import com.wheres.api.locality.domain.entity.Locality;
import com.wheres.api.locality.infrastructure.persistence.LocalityEntity;
import org.mapstruct.Mapper;

@Mapper(
        componentModel = "spring"
)
public interface LocalityMapper {

    Locality toDomain(LocalityEntity entity);

    LocalityEntity toEntity(Locality domain);
}