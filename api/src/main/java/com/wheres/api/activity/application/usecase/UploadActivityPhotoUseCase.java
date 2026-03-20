package com.wheres.api.activity.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.activity.domain.entity.Activity;
import com.wheres.api.activity.domain.repository.ActivityRepository;
import com.wheres.api.shared.exception.AccessForbiddenException;
import com.wheres.api.shared.exception.RecordNotFoundException;
import com.wheres.api.upload.application.dto.FileInput;
import com.wheres.api.upload.application.dto.UploadContext;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class UploadActivityPhotoUseCase {

    private final ActivityRepository activityRepository;
    private final AccountGateway accountGateway;
    private final StorageGateway storageGateway;

    public UploadActivityPhotoUseCase(ActivityRepository activityRepository,
                                       AccountGateway accountGateway,
                                       StorageGateway storageGateway) {
        this.activityRepository = activityRepository;
        this.accountGateway = accountGateway;
        this.storageGateway = storageGateway;
    }

    @Transactional
    public Activity execute(String slug, FileInput fileInput) {
        if (fileInput == null || fileInput.content() == null || !fileInput.contentType().startsWith("image/")) {
            throw new IllegalArgumentException("Only image files are allowed.");
        }

        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        Activity activity = activityRepository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException("activity " + slug));

        if (!activity.getOwnerAccountId().equals(accountId)) {
            throw new AccessForbiddenException();
        }

        var context = new UploadContext("activities", activity.getId().toString(), "photos");
        String photoUrl = storageGateway.uploadFile(fileInput, context);

        List<String> photos = new ArrayList<>(activity.getPhotoUrls());
        photos.add(photoUrl);
        activity.setPhotoUrls(photos);

        return activityRepository.save(activity);
    }
}
