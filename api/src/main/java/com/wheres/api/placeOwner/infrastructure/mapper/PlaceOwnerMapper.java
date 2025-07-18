package com.wheres.api.placeOwner.infrastructure.mapper;

import com.wheres.api.account.entity.Account;
import com.wheres.api.placeOwner.domain.entity.PlaceOwner;
import com.wheres.api.placeOwner.infrastructure.persistence.PlaceOwnerEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel ="spring")
public interface PlaceOwnerMapper {

    @Mapping(source = "accountId", target = "account", qualifiedByName = "mapAccount")
    PlaceOwnerEntity toEntity(PlaceOwner placeOwner);

    @Mapping(source = "account.id", target = "accountId")
    PlaceOwner toDomain(PlaceOwnerEntity entity);

    @Named("mapAccount")
    default Account mapAccount(Long accountId) {
        if (accountId == null) {
            return null;
        }
        Account account = new Account();
        account.setId(accountId);
        return account;
    }
}
