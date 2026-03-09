package com.wheres.api.serviceProvider.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.serviceProvider.domain.entity.ServiceProvider;
import com.wheres.api.serviceProvider.domain.event.ServiceProviderSavedEvent;
import com.wheres.api.serviceProvider.domain.repository.ServiceProviderRepository;
import com.wheres.api.shared.exception.AccessForbiddenException;
import com.wheres.api.shared.exception.RecordNotFoundException;
import com.wheres.api.upload.application.dto.FileInput;
import com.wheres.api.upload.application.dto.UploadContext;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class UploadServiceProviderGalleryPhotoUseCase {

    private final ServiceProviderRepository serviceProviderRepository;
    private final AccountGateway accountGateway;
    private final StorageGateway storageGateway;
    private final ApplicationEventPublisher eventPublisher;

    public UploadServiceProviderGalleryPhotoUseCase(
            ServiceProviderRepository serviceProviderRepository,
            AccountGateway accountGateway,
            StorageGateway storageGateway,
            ApplicationEventPublisher eventPublisher) {
        this.serviceProviderRepository = serviceProviderRepository;
        this.accountGateway = accountGateway;
        this.storageGateway = storageGateway;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public ServiceProvider execute(String aliasName, FileInput fileInput) {
        if (fileInput == null || fileInput.content() == null || !fileInput.contentType().startsWith("image/")) {
            throw new IllegalArgumentException("Only image files are allowed.");
        }

        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        ServiceProvider profile = serviceProviderRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new RecordNotFoundException("service provider " + aliasName));

        if (!profile.getOwnerAccountId().equals(accountId)) {
            throw new AccessForbiddenException();
        }

        var context = new UploadContext("service_providers", profile.getId().toString(), "gallery");
        String photoUrl = storageGateway.uploadFile(fileInput, context);

        List<String> updated = new ArrayList<>(profile.getGalleryUrls());
        updated.add(photoUrl);
        profile.setGalleryUrls(updated);

        ServiceProvider saved = serviceProviderRepository.save(profile);
        eventPublisher.publishEvent(new ServiceProviderSavedEvent(saved));
        return saved;
    }
}
