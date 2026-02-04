package com.wheres.api.person.infrastructure.mapper;

import com.wheres.api.alias.infrastructure.mapper.AliasMapper;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.infrastructure.persistence.PersonEntity;
import com.wheres.api.shared.feature.infrastructure.mapper.ProfileMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {ProfileMapper.class, AliasMapper.class}
)
public interface PersonMapper {

    @Mapping(source = "aliasEntity", target = "alias")
    @Mapping(target = "account", ignore = true)
    @Mapping(source = "accountEntity.id", target = "accountId")
    Person toDomain(PersonEntity entity);

    @Mapping(source = "alias", target = "aliasEntity")
    @Mapping(target = "accountEntity", ignore = true)
    PersonEntity toEntity(Person person);
}