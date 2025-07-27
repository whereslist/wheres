package com.wheres.api.district.infrastructure.mapper;

import com.wheres.api.city.infrastructure.mapper.CityMapper;
import com.wheres.api.district.domain.entity.District;
import com.wheres.api.district.infrastructure.persistence.DistrictEntity;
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
public interface DistrictMapper {

    @Mapping(source = "cityEntity", target = "city")
    @Mapping(source = "textEntity", target = "text")
    District toDomain(DistrictEntity entity);

    @Mapping(source = "city", target = "cityEntity")
    @Mapping(source = "text", target = "textEntity")
    DistrictEntity toEntity(District domain);
}