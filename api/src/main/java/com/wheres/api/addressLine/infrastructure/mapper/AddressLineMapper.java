package com.wheres.api.addressLine.infrastructure.mapper;

import com.wheres.api.addressLine.domain.entity.AddressLine;
import com.wheres.api.addressLine.infrastructure.persistence.AddressLineEntity;
import com.wheres.api.district.infrastructure.mapper.DistrictMapper; // Supondo que exista
import com.wheres.api.postalCode.infrastructure.mapper.PostalCodeMapper; // Supondo que exista
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = { DistrictMapper.class, PostalCodeMapper.class }
)
public interface AddressLineMapper {

    @Mapping(source = "districtEntity", target = "district")
    @Mapping(source = "postalCodeEntity", target = "postalCode")
    AddressLine toDomain(AddressLineEntity entity);

    @Mapping(source = "district", target = "districtEntity")
    @Mapping(source = "postalCode", target = "postalCodeEntity")
    AddressLineEntity toEntity(AddressLine addressLine);
}