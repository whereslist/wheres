package com.whereslist.api.address.infrastructure.mapper;

import com.whereslist.api.address.domain.entity.Address;
import com.whereslist.api.address.infrastructure.persistence.AddressEntity;
import com.whereslist.api.addressLine.infrastructure.mapper.AddressLineMapper;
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
