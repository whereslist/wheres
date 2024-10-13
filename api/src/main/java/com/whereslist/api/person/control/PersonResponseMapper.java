package com.whereslist.api.person.control;

import com.whereslist.api.person.boundary.PersonProfileResponseDTO;
import com.whereslist.api.person.boundary.PersonResponseDTO;
import com.whereslist.api.person.entity.Person;
import org.springframework.stereotype.Component;

@Component
public class PersonResponseMapper {

    public PersonResponseDTO toPersonDTO(Person person) {

        if (person == null) {
            return null;
        }

        return new PersonResponseDTO(person.getId(), person.getName(), person.getAlias().getAliasName(),
                person.getDescription(), person.getCreatedAt(), person.getExpiresAt());
    }

    public PersonProfileResponseDTO toPersonProfileDTO(Person person) {

        if (person == null) {
            return null;
        }

        return new PersonProfileResponseDTO(person.getId(), person.getName(), person.getAlias().getAliasName(),
                person.getDescription(), person.getCreatedAt());
    }

}
