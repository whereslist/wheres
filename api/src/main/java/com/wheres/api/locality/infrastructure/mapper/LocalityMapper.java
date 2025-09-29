package com.wheres.api.locality.infrastructure.mapper;

import com.wheres.api.city.infrastructure.mapper.CityMapper;
import com.wheres.api.locality.domain.entity.Locality;
import com.wheres.api.locality.infrastructure.persistence.LocalityEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {
                CityMapper.class
        }
)
public interface LocalityMapper {

    @Mapping(source = "cityEntity", target = "city")
    Locality toDomain(LocalityEntity entity);

    @Mapping(source = "city", target = "cityEntity")
    LocalityEntity toEntity(Locality domain);
}