package com.wheres.api.city.infrastructure.mapper;

import com.wheres.api.city.domain.entity.City;
import com.wheres.api.city.infrastructure.persistence.CityEntity;
import com.wheres.api.region.infrastructure.mapper.RegionMapper;
import com.wheres.api.text.infrastructure.mapper.TextMapper;
import com.wheres.api.timeZone.infrastructure.mapper.TimeZoneMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {RegionMapper.class, TextMapper.class, TimeZoneMapper.class}
)
public interface CityMapper {

    @Mapping(source = "regionEntity", target = "region")
    @Mapping(source = "timeZoneEntity", target = "timeZone")
    City toDomain(CityEntity entity);

    @Mapping(source = "region", target = "regionEntity")
    @Mapping(source = "timeZone", target = "timeZoneEntity")
    CityEntity toEntity(City city);
}
