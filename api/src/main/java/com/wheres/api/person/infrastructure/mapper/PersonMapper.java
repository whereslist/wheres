package com.wheres.api.person.infrastructure.mapper;

import com.wheres.api.alias.infrastructure.persistence.AliasEntity;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.infrastructure.persistence.PersonEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PersonMapper {

    @Mapping(source = "aliasEntity.id", target = "aliasId")
    @Mapping(source = "aliasEntity.aliasName", target = "aliasName")
    @Mapping(source = "account.id", target = "accountId")
    Person toDomain(PersonEntity entity);

    @Mapping(source = "aliasId", target = "aliasEntity")
    @Mapping(source = "accountId", target = "account.id")
    PersonEntity toEntity(Person person);

    default AliasEntity mapAlias(Long aliasId) {
        if (aliasId == null) {
            return null;
        }
        AliasEntity alias = new AliasEntity();
        alias.setId(aliasId);
        return alias;
    }
}