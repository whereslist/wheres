package com.wheres.api.event.infrastructure.presenter;

import com.wheres.api.event.application.dto.EventProfileResponseDTO;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.shared.feature.application.dto.ProfileDTO;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Presenter for Event data transformation to DTOs.
 */
@Component
public class EventPresenter {

    private final StorageGateway storageGateway;

    public EventPresenter(StorageGateway storageGateway) {
        this.storageGateway = storageGateway;
    }

    public EventProfileResponseDTO toEventProfileResponseDTO(Event event, boolean isFollowing, boolean isConfirmed) {
        if (event == null) {
            return null;
        }

        String photoUrl = event.getPhotoUrl() != null ? event.getPhotoUrl() : null;
        String securePhotoUrl = photoUrl != null ? generateSecurePhotoUrl(photoUrl) : null;

        var profileDto = new ProfileDTO(
                event.getName(),
                event.getDescription(),
                securePhotoUrl
        );

        return new EventProfileResponseDTO(
                profileDto,
                event.getAliasName(),
                event.getStartDate(),
                event.getEndDate(),
                event.getEventType(),
                event.getStatus(),
                event.getCapacity(),
                event.getConfirmedCount(),
                event.getExternalUrl(),
                event.getPlaceAliasName(),
                event.getPlaceName(),
                event.getAddressFormatted(),
                event.isPastEvent(),
                event.isFull(),
                event.isHappening(),
                isFollowing,
                isConfirmed
        );
    }

    private String generateSecurePhotoUrl(String photoPath) {
        return storageGateway.generateTemporaryAccessUrl(
                photoPath,
                Duration.ofMinutes(5)
        );
    }
}
