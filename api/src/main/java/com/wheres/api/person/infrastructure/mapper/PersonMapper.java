package com.wheres.api.person.infrastructure.mapper;

import com.wheres.api.account.infrastructure.mapper.AccountMapper;
import com.wheres.api.alias.infrastructure.mapper.AliasMapper;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.infrastructure.persistence.PersonEntity;
import com.wheres.api.shared.feature.infrastructure.mapper.ProfileMapper;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {
                ProfileMapper.class,
                AliasMapper.class,
                AccountMapper.class
        }
)
public interface PersonMapper {

    /**
     * Mapeia a entidade de persistência (PersonEntity) para a entidade de domínio (Person).
     */
    @Mapping(source = "aliasEntity", target = "alias")
    @Mapping(source = "accountEntity", target = "account")
    Person toDomain(PersonEntity entity);

    /**
     * Mapeia a entidade de domínio (Person) para a entidade de persistência (PersonEntity).
     *
     * @InheritInverseConfiguration inverte os mappings de "toDomain", evitando duplicação.
     */
    @InheritInverseConfiguration
    PersonEntity toEntity(Person person);
}
