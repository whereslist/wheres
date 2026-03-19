package com.wheres.api.neighborhoodAlert.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.neighborhoodAlert.infrastructure.persistence.SpringDataNeighborhoodAlertRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeleteNeighborhoodAlertUseCase {

    private final SpringDataNeighborhoodAlertRepository repository;
    private final AccountGateway accountGateway;

    public DeleteNeighborhoodAlertUseCase(SpringDataNeighborhoodAlertRepository repository,
                                       AccountGateway accountGateway) {
        this.repository = repository;
        this.accountGateway = accountGateway;
    }

    @Transactional
    public void execute(String slug) {
        var accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        var entity = repository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException("Alert not found: " + slug));

        if (!entity.getCreatorAccountId().equals(accountId)) {
            throw new SecurityException("Not authorized to delete this alert");
        }

        repository.delete(entity);
    }
}
