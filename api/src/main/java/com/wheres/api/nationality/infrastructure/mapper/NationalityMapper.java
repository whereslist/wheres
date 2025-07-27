package com.wheres.api.nationality.infrastructure.mapper;

import com.wheres.api.country.infrastructure.mapper.CountryMapper;
import com.wheres.api.nationality.domain.entity.Nationality;
import com.wheres.api.nationality.infrastructure.persistence.NationalityEntity;
import com.wheres.api.text.infrastructure.mapper.TextMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {TextMapper.class, CountryMapper.class})
public interface NationalityMapper {

    @Mapping(source = "textEntity", target = "text")
    @Mapping(source = "countryEntity", target = "country")
    Nationality toDomain(NationalityEntity entity);

    @Mapping(source = "text", target = "textEntity")
    @Mapping(source = "country", target = "countryEntity")
    NationalityEntity toEntity(Nationality nationality);

}