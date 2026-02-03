package com.wheres.api.street.infrastructure.mapper;

import com.wheres.api.city.infrastructure.mapper.CityMapper;
import com.wheres.api.locality.infrastructure.mapper.LocalityMapper;
import com.wheres.api.postalCode.infrastructure.mapper.PostalCodeMapper;
import com.wheres.api.street.domain.entity.Street;
import com.wheres.api.street.infrastructure.persistence.StreetEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {CityMapper.class, LocalityMapper.class, PostalCodeMapper.class}
)
public interface StreetMapper {

    @Mapping(source ="cityEntity", target = "city")
    @Mapping(source = "localityEntity", target = "locality")
    @Mapping(source = "postalCodeEntity", target = "postalCode")
    Street toDomain(StreetEntity entity);

    @Mapping(source = "city", target = "cityEntity")
    @Mapping(source = "locality", target = "localityEntity")
    @Mapping(source = "postalCode", target = "postalCodeEntity")
    StreetEntity toEntity(Street street);
}