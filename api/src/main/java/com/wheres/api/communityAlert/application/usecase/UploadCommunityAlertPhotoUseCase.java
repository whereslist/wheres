package com.wheres.api.communityAlert.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.communityAlert.domain.entity.CommunityAlert;
import com.wheres.api.communityAlert.infrastructure.mapper.CommunityAlertMapper;
import com.wheres.api.communityAlert.infrastructure.persistence.CommunityAlertEntity;
import com.wheres.api.communityAlert.infrastructure.persistence.SpringDataCommunityAlertRepository;
import com.wheres.api.shared.exception.AccessForbiddenException;
import com.wheres.api.shared.exception.RecordNotFoundException;
import com.wheres.api.upload.application.dto.FileInput;
import com.wheres.api.upload.application.dto.UploadContext;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UploadCommunityAlertPhotoUseCase {

    private final SpringDataCommunityAlertRepository repository;
    private final CommunityAlertMapper mapper;
    private final AccountGateway accountGateway;
    private final StorageGateway storageGateway;

    public UploadCommunityAlertPhotoUseCase(SpringDataCommunityAlertRepository repository,
                                            CommunityAlertMapper mapper,
                                            AccountGateway accountGateway,
                                            StorageGateway storageGateway) {
        this.repository = repository;
        this.mapper = mapper;
        this.accountGateway = accountGateway;
        this.storageGateway = storageGateway;
    }

    @Transactional
    public CommunityAlert execute(String slug, FileInput fileInput) {
        if (fileInput == null || fileInput.content() == null
                || fileInput.contentType() == null
                || !fileInput.contentType().startsWith("image/")) {
            throw new IllegalArgumentException("Only image files are allowed.");
        }

        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        CommunityAlertEntity entity = repository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException(slug));

        if (!entity.getCreatorAccountId().equals(accountId)) {
            throw new AccessForbiddenException();
        }

        if (entity.getPhotoUrl() != null && !entity.getPhotoUrl().isBlank()) {
            try { storageGateway.deleteFile(entity.getPhotoUrl()); } catch (Exception ignored) {}
        }

        var context = new UploadContext("alerts", entity.getId().toString(), "photos");
        String photoUrl = storageGateway.uploadFile(fileInput, context);
        entity.setPhotoUrl(photoUrl);

        return mapper.toDomain(repository.save(entity));
    }
}
