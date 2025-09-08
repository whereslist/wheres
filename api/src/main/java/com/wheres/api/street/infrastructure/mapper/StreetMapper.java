package com.wheres.api.street.infrastructure.mapper;

import com.wheres.api.street.domain.entity.Street;
import com.wheres.api.street.infrastructure.persistence.StreetEntity;
import com.wheres.api.district.infrastructure.mapper.DistrictMapper; // Supondo que exista
import com.wheres.api.postalCode.infrastructure.mapper.PostalCodeMapper; // Supondo que exista
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = { DistrictMapper.class, PostalCodeMapper.class }
)
public interface StreetMapper {

    @Mapping(source = "districtEntity", target = "district")
    @Mapping(source = "postalCodeEntity", target = "postalCode")
    Street toDomain(StreetEntity entity);

    @Mapping(source = "district", target = "districtEntity")
    @Mapping(source = "postalCode", target = "postalCodeEntity")
    StreetEntity toEntity(Street street);
}