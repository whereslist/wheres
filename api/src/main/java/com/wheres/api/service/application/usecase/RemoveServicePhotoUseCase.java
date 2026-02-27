package com.wheres.api.service.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.service.domain.entity.Service;
import com.wheres.api.service.domain.event.ServiceSavedEvent;
import com.wheres.api.service.domain.repository.ServiceRepository;
import com.wheres.api.shared.exception.AccessForbiddenException;
import com.wheres.api.shared.exception.RecordNotFoundException;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@org.springframework.stereotype.Service
public class RemoveServicePhotoUseCase {

    private final ServiceRepository serviceRepository;
    private final AccountGateway accountGateway;
    private final StorageGateway storageGateway;
    private final ApplicationEventPublisher eventPublisher;

    public RemoveServicePhotoUseCase(ServiceRepository serviceRepository,
                                     AccountGateway accountGateway,
                                     StorageGateway storageGateway,
                                     ApplicationEventPublisher eventPublisher) {
        this.serviceRepository = serviceRepository;
        this.accountGateway = accountGateway;
        this.storageGateway = storageGateway;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Service execute(String slug, int index) {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        Service service = serviceRepository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException(slug));

        if (!service.getOwnerAccountId().equals(accountId)) {
            throw new AccessForbiddenException();
        }

        List<String> current = service.getPhotoUrls();
        if (index < 0 || index >= current.size()) {
            throw new IllegalArgumentException("Invalid photo index");
        }

        String pathToDelete = current.get(index);
        if (!pathToDelete.startsWith("http://") && !pathToDelete.startsWith("https://")) {
            storageGateway.deleteFile(pathToDelete);
        }

        List<String> updated = new ArrayList<>(current);
        updated.remove(index);
        service.setPhotoUrls(updated);
        Service saved = serviceRepository.save(service);
        eventPublisher.publishEvent(new ServiceSavedEvent(saved));
        return saved;
    }
}
