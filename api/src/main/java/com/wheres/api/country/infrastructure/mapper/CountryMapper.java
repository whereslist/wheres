package com.wheres.api.country.infrastructure.mapper;

import com.wheres.api.country.domain.entity.Country;
import com.wheres.api.country.infrastructure.persistence.CountryEntity;
import com.wheres.api.text.infrastructure.mapper.TextMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {TextMapper.class}
)
public interface CountryMapper {

    @Mapping(source = "textEntity", target = "text")
    Country toDomain(CountryEntity entity);

    @Mapping(source = "text", target = "textEntity")
    CountryEntity toEntity(Country country);
}