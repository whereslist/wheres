package com.wheres.api.neighborhood.infrastructure.mapper;

import com.wheres.api.locality.infrastructure.mapper.LocalityMapper;
import com.wheres.api.neighborhood.domain.entity.Neighborhood;
import com.wheres.api.neighborhood.infrastructure.persistence.NeighborhoodEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {LocalityMapper.class})
public interface NeighborhoodMapper {
    @Mapping(source = "localityEntity", target = "locality")
    Neighborhood toDomain(NeighborhoodEntity entity);

    @Mapping(source = "locality", target = "localityEntity")
    NeighborhoodEntity toEntity(Neighborhood neighborhood);
}
