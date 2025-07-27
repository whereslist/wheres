package com.wheres.api.person.infrastructure.presenter;

import com.wheres.api.person.application.dto.PersonProfileResponseDTO;
import com.wheres.api.person.application.dto.PersonResponseDTO;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.shared.feature.application.dto.ProfileDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PersonPresenter {

    @Value("${file.upload.base-url}")
    private String baseUrl;

    public PersonResponseDTO toPersonResponseDTO(Person person) {
        if (person == null) {
            return null;
        }
        String photoUrl = person.getPhotoUrl() != null ? baseUrl + person.getPhotoUrl() : null;
        return new PersonResponseDTO(
                person.getName(),
                photoUrl,
                person.getAliasName(),
                person.getDescription(),
                person.getCreatedAt(),
                person.getExpiresAt()
        );
    }

    public PersonProfileResponseDTO toPersonProfileResponseDTO(Person person) {
        String photoUrl = person.getPhotoUrl() != null ? baseUrl + person.getPhotoUrl() : null;
        ProfileDTO profileDTO = new ProfileDTO(
                person.getName(),
                person.getDescription(),
                photoUrl
        );

        return new PersonProfileResponseDTO(
                profileDTO,
                person.getAliasName(),
                person.getCreatedAt()
        );
    }
}