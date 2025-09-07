package com.wheres.api.region.infrastructure.mapper;

import com.wheres.api.country.infrastructure.mapper.CountryMapper;
import com.wheres.api.region.domain.entity.Region;
import com.wheres.api.region.infrastructure.persistence.RegionEntity;
import com.wheres.api.text.infrastructure.mapper.TextMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {CountryMapper.class, TextMapper.class}
)
public interface RegionMapper {

    @Mapping(source = "countryEntity", target = "country")
    @Mapping(source = "textEntity", target = "text")
    Region toDomain(RegionEntity entity);

    @Mapping(source = "country", target = "countryEntity")
    @Mapping(source = "text", target = "textEntity")
    RegionEntity toEntity(Region domain);
}
