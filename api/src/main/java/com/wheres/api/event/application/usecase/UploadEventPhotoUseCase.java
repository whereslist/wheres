package com.wheres.api.event.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.event.application.dto.EventOutput;
import com.wheres.api.event.domain.repository.EventRepository;
import com.wheres.api.follow.domain.entity.TargetType;
import com.wheres.api.follow.domain.repository.FollowRepository;
import com.wheres.api.shared.exception.AccessForbiddenException;
import com.wheres.api.shared.exception.RecordNotFoundException;
import com.wheres.api.upload.application.dto.FileInput;
import com.wheres.api.upload.application.dto.UploadContext;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Use case for uploading event photos.
 */
@Service
public class UploadEventPhotoUseCase {

    private final EventRepository eventRepository;
    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final FollowRepository followRepository;
    private final StorageGateway storageGateway;

    public UploadEventPhotoUseCase(EventRepository eventRepository,
                                   GetCurrentAccountUseCase getCurrentAccountUseCase,
                                   FollowRepository followRepository,
                                   StorageGateway storageGateway) {
        this.eventRepository = eventRepository;
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.followRepository = followRepository;
        this.storageGateway = storageGateway;
    }

    @Transactional
    public EventOutput execute(String eventAlias, FileInput fileInput) {
        var account = getCurrentAccountUseCase.execute();
        var event = eventRepository.findByAliasName(eventAlias)
                .orElseThrow(() -> new RecordNotFoundException(eventAlias));

        if (!event.getOwnerAccountId().equals(account.getId())) {
            throw new AccessForbiddenException();
        }

        String oldPhotoPath = event.getPhotoUrl();

        // If a photo already exists, delete the old one before uploading the new one
        if (oldPhotoPath != null && !oldPhotoPath.isBlank()) {
            storageGateway.deleteFile(oldPhotoPath);
        }

        var context = new UploadContext("events", event.getId().toString(), "profile-photos");
        String newPhotoPath = storageGateway.uploadFile(fileInput, context);

        event.setPhotoUrl(newPhotoPath);
        eventRepository.save(event);

        boolean isFollowing = followRepository.findByFollowerAndTarget(
                account.getId(),
                TargetType.EVENT,
                event.getId()
        ).isPresent();

        boolean isConfirmed = event.isParticipantConfirmed(account.getId());

        return new EventOutput(event, isFollowing, isConfirmed, false);
    }
}
