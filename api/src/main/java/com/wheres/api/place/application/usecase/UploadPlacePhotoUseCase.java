package com.wheres.api.place.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.follow.domain.entity.TargetType;
import com.wheres.api.follow.domain.repository.FollowRepository;
import com.wheres.api.place.application.dto.FindPlaceOutput;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.shared.exception.AccessForbiddenException;
import com.wheres.api.shared.exception.RecordNotFoundException;
import com.wheres.api.upload.application.dto.FileInput;
import com.wheres.api.upload.application.dto.UploadContext;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UploadPlacePhotoUseCase {

    private final PlaceRepository placeRepository;
    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final FollowRepository followRepository;
    private final StorageGateway storageGateway;

    public UploadPlacePhotoUseCase(PlaceRepository placeRepository,
                                   GetCurrentAccountUseCase getCurrentAccountUseCase,
                                   FollowRepository followRepository,
                                   StorageGateway storageGateway) {
        this.placeRepository = placeRepository;
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.followRepository = followRepository;
        this.storageGateway = storageGateway;
    }

    @Transactional
    public FindPlaceOutput execute(String placeAlias, FileInput fileInput) {
        var account = getCurrentAccountUseCase.execute();
        var place = placeRepository.findByAliasName(placeAlias)
                .orElseThrow(() -> new RecordNotFoundException(placeAlias));

        if (!place.getPlaceOwnerAccountId().equals(account.getId())) {
            throw new AccessForbiddenException();
        }

        String oldPhotoPath = place.getPhotoUrl();

        // If a photo already exists, delete the old one before uploading the new one
        if (oldPhotoPath != null && !oldPhotoPath.isBlank()) {
            storageGateway.deleteFile(oldPhotoPath);
        }

        var context = new UploadContext("places", place.getId().toString(), "profile-photos");
        String newPhotoPath = storageGateway.uploadFile(fileInput, context);

        place.setPhotoUrl(newPhotoPath);
        placeRepository.save(place);

        boolean isFollowing = followRepository.findByFollowerAndTarget(
                account.getId(),
                TargetType.PLACE,
                place.getId()
        ).isPresent();

        return new FindPlaceOutput(place, isFollowing);
    }

}
