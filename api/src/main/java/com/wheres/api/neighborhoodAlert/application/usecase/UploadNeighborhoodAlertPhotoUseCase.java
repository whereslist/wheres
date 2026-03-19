package com.wheres.api.neighborhoodAlert.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.neighborhoodAlert.domain.entity.NeighborhoodAlert;
import com.wheres.api.neighborhoodAlert.infrastructure.mapper.NeighborhoodAlertMapper;
import com.wheres.api.neighborhoodAlert.infrastructure.persistence.NeighborhoodAlertEntity;
import com.wheres.api.neighborhoodAlert.infrastructure.persistence.SpringDataNeighborhoodAlertRepository;
import com.wheres.api.shared.exception.AccessForbiddenException;
import com.wheres.api.shared.exception.RecordNotFoundException;
import com.wheres.api.upload.application.dto.FileInput;
import com.wheres.api.upload.application.dto.UploadContext;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UploadNeighborhoodAlertPhotoUseCase {

    private final SpringDataNeighborhoodAlertRepository repository;
    private final NeighborhoodAlertMapper mapper;
    private final AccountGateway accountGateway;
    private final StorageGateway storageGateway;

    public UploadNeighborhoodAlertPhotoUseCase(SpringDataNeighborhoodAlertRepository repository,
                                            NeighborhoodAlertMapper mapper,
                                            AccountGateway accountGateway,
                                            StorageGateway storageGateway) {
        this.repository = repository;
        this.mapper = mapper;
        this.accountGateway = accountGateway;
        this.storageGateway = storageGateway;
    }

    @Transactional
    public NeighborhoodAlert execute(String slug, FileInput fileInput) {
        if (fileInput == null || fileInput.content() == null
                || fileInput.contentType() == null
                || !fileInput.contentType().startsWith("image/")) {
            throw new IllegalArgumentException("Only image files are allowed.");
        }

        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        NeighborhoodAlertEntity entity = repository.findBySlug(slug)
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
