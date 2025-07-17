package com.whereslist.api.person.control;

import com.whereslist.api.person.entity.Person;
import com.whereslist.api.search.domain.entity.PersonDocument;

import org.springframework.stereotype.Component;

@Component
public class PersonRequestMapper {

    public PersonDocument toPersonDocument(Person person) {
        if (person == null) {
            return null;
        }
        PersonDocument personDocument = new PersonDocument();
        personDocument.setId(person.getId());
        personDocument.setAlias(person.getAliasEntity().getAliasName());
        personDocument.setName(person.getName());
        personDocument.setDescription(person.getDescription());
        return personDocument;
    }
}
