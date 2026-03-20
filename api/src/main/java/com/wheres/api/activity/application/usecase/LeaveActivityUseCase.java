package com.wheres.api.activity.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.activity.domain.entity.Activity;
import com.wheres.api.activity.domain.entity.ActivityParticipant;
import com.wheres.api.activity.domain.repository.ActivityParticipantRepository;
import com.wheres.api.activity.domain.repository.ActivityRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class LeaveActivityUseCase {

    private final ActivityRepository activityRepository;
    private final ActivityParticipantRepository participantRepository;
    private final AccountGateway accountGateway;

    public LeaveActivityUseCase(ActivityRepository activityRepository,
                                ActivityParticipantRepository participantRepository,
                                AccountGateway accountGateway) {
        this.activityRepository = activityRepository;
        this.participantRepository = participantRepository;
        this.accountGateway = accountGateway;
    }

    public void execute(String slug) {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        Activity activity = activityRepository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException("activity " + slug));

        ActivityParticipant participant = participantRepository
                .findByActivityIdAndAccountId(activity.getId(), accountId)
                .orElseThrow(() -> new RecordNotFoundException("participation not found"));

        participantRepository.delete(participant);

        activity.setParticipantCount(participantRepository.countByActivityId(activity.getId()));
        activityRepository.save(activity);
    }
}
