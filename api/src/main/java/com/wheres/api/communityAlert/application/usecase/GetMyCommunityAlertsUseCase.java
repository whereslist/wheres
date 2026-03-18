package com.wheres.api.communityAlert.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.communityAlert.domain.entity.CommunityAlert;
import com.wheres.api.communityAlert.infrastructure.mapper.CommunityAlertMapper;
import com.wheres.api.communityAlert.infrastructure.persistence.SpringDataCommunityAlertRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class GetMyCommunityAlertsUseCase {

    private final SpringDataCommunityAlertRepository repository;
    private final CommunityAlertMapper mapper;
    private final AccountGateway accountGateway;

    public GetMyCommunityAlertsUseCase(SpringDataCommunityAlertRepository repository,
                                       CommunityAlertMapper mapper,
                                       AccountGateway accountGateway) {
        this.repository = repository;
        this.mapper = mapper;
        this.accountGateway = accountGateway;
    }

    public List<CommunityAlert> execute() {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();
        return repository.findByCreatorAccountIdOrderByCreatedAtDesc(accountId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }
}
