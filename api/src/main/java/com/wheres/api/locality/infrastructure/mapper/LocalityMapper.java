package com.wheres.api.locality.infrastructure.mapper;

import com.wheres.api.city.infrastructure.mapper.CityMapper;
import com.wheres.api.locality.domain.entity.Locality;
import com.wheres.api.locality.infrastructure.persistence.LocalityEntity;
import com.wheres.api.text.infrastructure.mapper.TextMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {
                CityMapper.class,
                TextMapper.class
        }
)
public interface LocalityMapper {

    @Mapping(source = "cityEntity", target = "city")
    @Mapping(source = "textEntity", target = "text")
    Locality toDomain(LocalityEntity entity);

    @Mapping(source = "city", target = "cityEntity")
    @Mapping(source = "text", target = "textEntity")
    LocalityEntity toEntity(Locality domain);
}