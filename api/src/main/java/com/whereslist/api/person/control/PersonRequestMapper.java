package com.whereslist.api.person.control;

import com.whereslist.api.elasticsearch.person.PersonDocument;
import com.whereslist.api.person.entity.Person;
import org.springframework.stereotype.Component;

@Component
public class PersonRequestMapper {

    public PersonDocument toPersonDocument(Person person) {
        if (person == null) {
            return null;
        }
        PersonDocument personDocument = new PersonDocument();
        personDocument.setId(person.getId());
        personDocument.setAlias(person.getAlias().getAliasName());
        personDocument.setName(person.getName());
        personDocument.setDescription(person.getDescription());
        return personDocument;
    }
}
