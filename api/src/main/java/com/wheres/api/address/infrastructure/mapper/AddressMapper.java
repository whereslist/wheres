package com.wheres.api.address.infrastructure.mapper;

import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.address.infrastructure.persistence.AddressEntity;
import com.wheres.api.street.infrastructure.mapper.StreetMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {StreetMapper.class}
)
public interface AddressMapper {

    @Mapping(source = "streetEntity", target = "street")
    Address toDomain(AddressEntity entity);

    @Mapping(source = "street", target = "streetEntity")
    AddressEntity toEntity(Address address);
}
