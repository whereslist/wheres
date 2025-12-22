package com.wheres.api.person.infrastructure.presenter;

import com.wheres.api.person.application.dto.PersonProfileResponseDTO;
import com.wheres.api.person.application.dto.PersonResponseDTO;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.shared.feature.application.dto.ProfileDTO;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class PersonPresenter {

    private final StorageGateway storageGateway;

    public PersonPresenter(StorageGateway storageGateway) {
        this.storageGateway = storageGateway;
    }

    public PersonResponseDTO toPersonResponseDTO(Person person) {
        if (person == null) {
            return null;
        }

        String photoUrl = person.getPhotoUrl() != null ? person.getPhotoUrl() : null;
        String securePhotoUrl = photoUrl != null ? generateSecurePhotoUrl(photoUrl) : null;

        return new PersonResponseDTO(
                person.getName(),
                securePhotoUrl,
                person.getAliasName(),
                person.getDescription(),
                person.getCreatedAt(),
                person.getExpiresAt()
        );
    }

    public PersonProfileResponseDTO toPersonProfileResponseDTO(Person person, boolean isFollowing) {
        String photoUrl = person.getPhotoUrl() != null ? person.getPhotoUrl() : null;
        String securePhotoUrl = photoUrl != null ? generateSecurePhotoUrl(photoUrl) : null;
        ProfileDTO profileDTO = new ProfileDTO(
                person.getName(),
                person.getDescription(),
                securePhotoUrl
        );

        return new PersonProfileResponseDTO(
                profileDTO,
                person.getAliasName(),
                person.getCreatedAt(),
                isFollowing
        );
    }

    private String generateSecurePhotoUrl(String photoPath) {
        return storageGateway.generateTemporaryAccessUrl(
                photoPath,
                Duration.ofMinutes(5)
        );
    }
}