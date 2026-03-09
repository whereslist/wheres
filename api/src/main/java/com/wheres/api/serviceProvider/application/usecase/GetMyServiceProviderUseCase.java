package com.wheres.api.serviceProvider.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.serviceProvider.application.dto.ServiceProviderResponseDTO;
import com.wheres.api.serviceProvider.domain.repository.ServiceProviderRepository;
import com.wheres.api.serviceProvider.infrastructure.presenter.ServiceProviderPresenter;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class GetMyServiceProviderUseCase {

    private final ServiceProviderRepository professionalProfileRepository;
    private final AccountGateway accountGateway;
    private final ServiceProviderPresenter presenter;

    public GetMyServiceProviderUseCase(
            ServiceProviderRepository professionalProfileRepository,
            AccountGateway accountGateway,
            ServiceProviderPresenter presenter) {
        this.professionalProfileRepository = professionalProfileRepository;
        this.accountGateway = accountGateway;
        this.presenter = presenter;
    }

    public Optional<ServiceProviderResponseDTO> execute() {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        return professionalProfileRepository.findByOwnerAccountId(accountId)
                .map(p -> presenter.toResponseDTO(p, false, false, 0L));
    }
}
