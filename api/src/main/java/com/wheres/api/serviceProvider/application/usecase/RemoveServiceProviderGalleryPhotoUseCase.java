package com.wheres.api.serviceProvider.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.serviceProvider.domain.entity.ServiceProvider;
import com.wheres.api.serviceProvider.domain.event.ServiceProviderSavedEvent;
import com.wheres.api.serviceProvider.domain.repository.ServiceProviderRepository;
import com.wheres.api.shared.exception.AccessForbiddenException;
import com.wheres.api.shared.exception.RecordNotFoundException;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class RemoveServiceProviderGalleryPhotoUseCase {

    private final ServiceProviderRepository serviceProviderRepository;
    private final AccountGateway accountGateway;
    private final StorageGateway storageGateway;
    private final ApplicationEventPublisher eventPublisher;

    public RemoveServiceProviderGalleryPhotoUseCase(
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
    public ServiceProvider execute(String aliasName, int index) {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        ServiceProvider profile = serviceProviderRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new RecordNotFoundException("service provider " + aliasName));

        if (!profile.getOwnerAccountId().equals(accountId)) {
            throw new AccessForbiddenException();
        }

        List<String> current = profile.getGalleryUrls();
        if (index < 0 || index >= current.size()) {
            throw new IllegalArgumentException("Invalid gallery photo index");
        }

        String pathToDelete = current.get(index);
        if (!pathToDelete.startsWith("http://") && !pathToDelete.startsWith("https://")) {
            storageGateway.deleteFile(pathToDelete);
        }

        List<String> updated = new ArrayList<>(current);
        updated.remove(index);
        profile.setGalleryUrls(updated);

        ServiceProvider saved = serviceProviderRepository.save(profile);
        eventPublisher.publishEvent(new ServiceProviderSavedEvent(saved));
        return saved;
    }
}
