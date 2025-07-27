package com.wheres.api.address.infrastructure.mapper;

import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.address.infrastructure.persistence.AddressEntity;
import com.wheres.api.addressLine.infrastructure.mapper.AddressLineMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = { AddressLineMapper.class }
)
public interface AddressMapper {

    @Mapping(source = "addressLineEntity", target = "addressLine")
    Address toDomain(AddressEntity entity);

    @Mapping(source = "addressLine", target = "addressLineEntity")
    AddressEntity toEntity(Address address);
}
