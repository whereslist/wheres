package com.wheres.api.address.infrastructure.mapper;

import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.address.infrastructure.persistence.AddressEntity;
import com.wheres.api.country.infrastructure.mapper.CountryMapper;
import com.wheres.api.region.infrastructure.mapper.RegionMapper;
import com.wheres.api.street.infrastructure.mapper.StreetMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {CountryMapper.class, RegionMapper.class, StreetMapper.class,}
)
public interface AddressMapper {

    @Mapping(source = "countryEntity", target = "country")
    @Mapping(source = "regionEntity", target = "region")
    @Mapping(source = "streetEntity", target = "street")
    Address toDomain(AddressEntity entity);

    @Mapping(source = "country", target = "countryEntity")
    @Mapping(source = "region", target = "regionEntity")
    @Mapping(source = "street", target = "streetEntity")
    AddressEntity toEntity(Address address);
}
