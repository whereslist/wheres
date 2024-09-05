package com.whereslist.api.person;

import com.whereslist.api.place.Place;
import com.whereslist.api.place.PlaceDocument;
import org.springframework.stereotype.Component;

@Component
public class PersonRequestMapper {

    public PersonDocument toPersonDocument(Person person) {
        if (person == null) {
            return null;
        }
        PersonDocument personDocument = new PersonDocument();
        personDocument.setId(person.getId());
        personDocument.setAlias(person.getAlias().getAliasNameWithAmpersand());
        personDocument.setName(person.getName());
        personDocument.setDescription(person.getDescription());
        return personDocument;
    }
}
