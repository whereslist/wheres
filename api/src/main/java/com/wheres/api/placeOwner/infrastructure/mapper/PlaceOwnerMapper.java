package com.wheres.api.placeOwner.infrastructure.mapper;

import com.wheres.api.account.infrastructure.mapper.AccountMapper;
import com.wheres.api.placeOwner.domain.entity.PlaceOwner;
import com.wheres.api.placeOwner.infrastructure.persistence.PlaceOwnerEntity;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {AccountMapper.class})
public interface PlaceOwnerMapper {

    @Mapping(source = "account", target = "accountEntity")
    PlaceOwnerEntity toEntity(PlaceOwner placeOwner);

    @InheritInverseConfiguration
    PlaceOwner toDomain(PlaceOwnerEntity entity);
}