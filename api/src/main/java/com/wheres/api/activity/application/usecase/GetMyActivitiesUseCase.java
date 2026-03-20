package com.wheres.api.activity.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.activity.domain.entity.Activity;
import com.wheres.api.activity.domain.repository.ActivityRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class GetMyActivitiesUseCase {

    private final ActivityRepository activityRepository;
    private final AccountGateway accountGateway;

    public GetMyActivitiesUseCase(ActivityRepository activityRepository, AccountGateway accountGateway) {
        this.activityRepository = activityRepository;
        this.accountGateway = accountGateway;
    }

    public Page<Activity> execute(Pageable pageable) {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();
        return activityRepository.findByOwnerAccountId(accountId, pageable);
    }
}
