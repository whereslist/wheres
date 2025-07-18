package com.wheres.api.postalCode.infrastructure.mapper;

import com.wheres.api.country.infrastructure.mapper.CountryMapper;
import com.wheres.api.postalCode.domain.entity.PostalCode;
import com.wheres.api.postalCode.infrastructure.persistence.PostalCodeEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {CountryMapper.class}
)
public interface PostalCodeMapper {

    @Mapping(source = "countryEntity", target = "country")
    PostalCode toDomain(PostalCodeEntity entity);

    @Mapping(source = "country", target = "countryEntity")
    PostalCodeEntity toEntity(PostalCode postalCode);
}