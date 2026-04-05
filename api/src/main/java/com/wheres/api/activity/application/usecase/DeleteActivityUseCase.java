package com.wheres.api.activity.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.activity.domain.entity.Activity;
import com.wheres.api.activity.domain.event.ActivityDeletedEvent;
import com.wheres.api.activity.domain.repository.ActivityRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class DeleteActivityUseCase {

    private final ActivityRepository activityRepository;
    private final AccountGateway accountGateway;
    private final ApplicationEventPublisher eventPublisher;

    public DeleteActivityUseCase(ActivityRepository activityRepository,
                                 AccountGateway accountGateway,
                                 ApplicationEventPublisher eventPublisher) {
        this.activityRepository = activityRepository;
        this.accountGateway = accountGateway;
        this.eventPublisher = eventPublisher;
    }

    public void execute(String slug) {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        Activity activity = activityRepository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException("activity " + slug));

        if (!activity.getOwnerAccountId().equals(accountId)) {
            throw new IllegalArgumentException("Not authorized to delete this activity");
        }

        activityRepository.delete(activity);
        eventPublisher.publishEvent(new ActivityDeletedEvent(activity));
    }
}
