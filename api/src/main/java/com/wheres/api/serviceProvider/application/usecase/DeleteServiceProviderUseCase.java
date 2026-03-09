package com.wheres.api.serviceProvider.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.serviceProvider.domain.entity.ServiceProvider;
import com.wheres.api.serviceProvider.domain.repository.ServiceProviderRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class DeleteServiceProviderUseCase {

    private final ServiceProviderRepository professionalProfileRepository;
    private final AccountGateway accountGateway;

    public DeleteServiceProviderUseCase(
            ServiceProviderRepository professionalProfileRepository,
            AccountGateway accountGateway) {
        this.professionalProfileRepository = professionalProfileRepository;
        this.accountGateway = accountGateway;
    }

    public void execute(String aliasName) {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        ServiceProvider profile = professionalProfileRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new RecordNotFoundException("professional profile " + aliasName));

        if (!profile.getOwnerAccountId().equals(accountId)) {
            throw new IllegalArgumentException("Not authorized to delete this professional profile");
        }

        professionalProfileRepository.delete(profile);
    }
}
