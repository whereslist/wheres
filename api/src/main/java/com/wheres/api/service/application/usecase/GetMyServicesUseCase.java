package com.wheres.api.service.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.service.domain.entity.Service;
import com.wheres.api.service.domain.repository.ServiceRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.UUID;

@org.springframework.stereotype.Service
public class GetMyServicesUseCase {

    private final ServiceRepository serviceRepository;
    private final AccountGateway accountGateway;

    public GetMyServicesUseCase(ServiceRepository serviceRepository, AccountGateway accountGateway) {
        this.serviceRepository = serviceRepository;
        this.accountGateway = accountGateway;
    }

    public Page<Service> execute(int page, int size) {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();
        return serviceRepository.findByOwnerAccountId(accountId, PageRequest.of(page, size));
    }
}
