package com.wheres.api.neighborhood.infrastructure.mapper;

import com.wheres.api.locality.infrastructure.mapper.LocalityMapper;
import com.wheres.api.neighborhood.domain.entity.Neighborhood;
import com.wheres.api.neighborhood.infrastructure.persistence.NeighborhoodEntity;
import com.wheres.api.text.infrastructure.mapper.TextMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {TextMapper.class, LocalityMapper.class})
public interface NeighborhoodMapper {
    @Mapping(source = "textEntity", target = "text")
    @Mapping(source = "localityEntity", target = "locality")
    Neighborhood toDomain(NeighborhoodEntity entity);

    @Mapping(source = "text", target = "textEntity")
    @Mapping(source = "locality", target = "localityEntity")
    NeighborhoodEntity toEntity(Neighborhood neighborhood);
}
