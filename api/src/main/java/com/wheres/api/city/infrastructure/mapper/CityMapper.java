package com.wheres.api.city.infrastructure.mapper;

import com.wheres.api.city.domain.entity.City;
import com.wheres.api.city.infrastructure.persistence.CityEntity;
import com.wheres.api.region.infrastructure.mapper.RegionMapper;
import com.wheres.api.text.infrastructure.mapper.TextMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {RegionMapper.class, TextMapper.class, TextMapper.class}
)
public interface CityMapper {

    @Mapping(source = "regionEntity", target = "region")
    @Mapping(source = "textEntity", target = "text")
    @Mapping(source = "timeZoneEntity", target = "timeZone")
    City toDomain(CityEntity entity);

    @Mapping(source = "region", target = "regionEntity")
    @Mapping(source = "text", target = "textEntity")
    @Mapping(source = "timeZone", target = "timeZoneEntity")
    CityEntity toEntity(City city);
}
