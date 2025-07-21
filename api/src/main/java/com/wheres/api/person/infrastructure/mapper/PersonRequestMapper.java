package com.wheres.api.person.infrastructure.mapper;

import com.wheres.api.person.infrastructure.persistence.PersonEntity;
import com.wheres.api.search.domain.entity.PersonDocument;

import org.springframework.stereotype.Component;

@Component
public class PersonRequestMapper {

    public PersonDocument toPersonDocument(PersonEntity personEntity) {
        if (personEntity == null) {
            return null;
        }
        PersonDocument personDocument = new PersonDocument();
        personDocument.setId(personEntity.getId());
        personDocument.setAlias(personEntity.getAliasEntity().getAliasName());
        personDocument.setName(personEntity.getName());
        personDocument.setDescription(personEntity.getDescription());
        return personDocument;
    }
}
