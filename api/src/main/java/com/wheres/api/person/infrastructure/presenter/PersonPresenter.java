package com.wheres.api.person.infrastructure.presenter;

import com.wheres.api.follow.domain.entity.TargetType;
import com.wheres.api.follow.domain.repository.FollowRepository;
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
    private final FollowRepository followRepository;

    public PersonPresenter(StorageGateway storageGateway, FollowRepository followRepository) {
        this.storageGateway = storageGateway;
        this.followRepository = followRepository;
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

    public PersonProfileResponseDTO toPersonProfileResponseDTO(Person person, boolean isFollowing, boolean isFavorite) {
        String photoUrl = person.getPhotoUrl() != null ? person.getPhotoUrl() : null;
        String securePhotoUrl = photoUrl != null ? generateSecurePhotoUrl(photoUrl) : null;
        ProfileDTO profileDTO = new ProfileDTO(
                person.getName(),
                person.getDescription(),
                securePhotoUrl
        );

        long followersCount = followRepository.countFollowers(TargetType.PERSON, person.getId());
        // followerId is account.id, not person.id
        long followingCount = person.getAccountId() != null
                ? followRepository.countFollowing(person.getAccountId())
                : 0;

        return new PersonProfileResponseDTO(
            profileDTO,
            person.getAliasName(),
            person.getCreatedAt(),
            isFollowing,
            isFavorite,
            followersCount,
            followingCount
        );
    }

    private String generateSecurePhotoUrl(String photoPath) {
        return storageGateway.generateTemporaryAccessUrl(
                photoPath,
                Duration.ofMinutes(5)
        );
    }
}