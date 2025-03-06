package com.whereslist.api.person.control;

import com.whereslist.api.person.boundary.PersonProfileResponseDTO;
import com.whereslist.api.person.boundary.PersonResponseDTO;
import com.whereslist.api.person.entity.Person;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PersonResponseMapper {

    @Value("${file.upload.base-url}")
    private String baseUrl;

    public PersonResponseDTO toPersonDTO(Person person) {

        if (person == null) {
            return null;
        }

        String photoUrl = null;
        if (person.getPhotoUrl() != null) {
            photoUrl = baseUrl + person.getPhotoUrl();
        }

        return new PersonResponseDTO(
                person.getId(),
                person.getName(),
                photoUrl,
                person.getAlias().getAliasName(),
                person.getDescription(),
                person.getCreatedAt(),
                person.getExpiresAt());
    }

    public PersonProfileResponseDTO toPersonProfileDTO(Person person) {

        if (person == null) {
            return null;
        }

        String photoUrl = null;
        if (person.getPhotoUrl() != null) {
            photoUrl = baseUrl + person.getPhotoUrl();
        }

        return new PersonProfileResponseDTO(
                person.getName(),
                photoUrl,
                person.getAlias().getAliasName(),
                person.getDescription(),
                person.getCreatedAt());
    }

}
