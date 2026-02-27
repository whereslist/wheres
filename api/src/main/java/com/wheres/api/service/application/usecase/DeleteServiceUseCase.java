package com.wheres.api.service.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.service.domain.entity.Service;
import com.wheres.api.service.domain.repository.ServiceRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;

import java.util.UUID;

@org.springframework.stereotype.Service
public class DeleteServiceUseCase {

    private final ServiceRepository serviceRepository;
    private final AccountGateway accountGateway;

    public DeleteServiceUseCase(ServiceRepository serviceRepository, AccountGateway accountGateway) {
        this.serviceRepository = serviceRepository;
        this.accountGateway = accountGateway;
    }

    public void execute(String slug) {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        Service service = serviceRepository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException(slug));

        if (!service.getOwnerAccountId().equals(accountId)) {
            throw new IllegalStateException("Not authorized to delete this service");
        }

        serviceRepository.delete(service);
    }
}
