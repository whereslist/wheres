package com.wheres.api.service.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.service.application.dto.ChangeServiceStatusRequestDTO;
import com.wheres.api.service.domain.entity.Service;
import com.wheres.api.service.domain.event.ServiceSavedEvent;
import com.wheres.api.service.domain.repository.ServiceRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.context.ApplicationEventPublisher;

import java.util.UUID;

@org.springframework.stereotype.Service
public class ChangeServiceStatusUseCase {

    private final ServiceRepository serviceRepository;
    private final AccountGateway accountGateway;
    private final ApplicationEventPublisher eventPublisher;

    public ChangeServiceStatusUseCase(ServiceRepository serviceRepository,
                                      AccountGateway accountGateway,
                                      ApplicationEventPublisher eventPublisher) {
        this.serviceRepository = serviceRepository;
        this.accountGateway = accountGateway;
        this.eventPublisher = eventPublisher;
    }

    public Service execute(String slug, ChangeServiceStatusRequestDTO dto) {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        Service service = serviceRepository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException(slug));

        if (!service.getOwnerAccountId().equals(accountId)) {
            throw new IllegalStateException("Not authorized to change this service's status");
        }

        service.setStatus(dto.status());
        Service saved = serviceRepository.save(service);
        eventPublisher.publishEvent(new ServiceSavedEvent(saved));
        return saved;
    }
}
