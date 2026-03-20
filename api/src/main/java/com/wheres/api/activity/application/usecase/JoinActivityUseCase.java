package com.wheres.api.activity.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.activity.domain.entity.Activity;
import com.wheres.api.activity.domain.entity.ActivityParticipant;
import com.wheres.api.activity.domain.model.ParticipantStatus;
import com.wheres.api.activity.domain.repository.ActivityParticipantRepository;
import com.wheres.api.activity.domain.repository.ActivityRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class JoinActivityUseCase {

    private final ActivityRepository activityRepository;
    private final ActivityParticipantRepository participantRepository;
    private final AccountGateway accountGateway;

    public JoinActivityUseCase(ActivityRepository activityRepository,
                               ActivityParticipantRepository participantRepository,
                               AccountGateway accountGateway) {
        this.activityRepository = activityRepository;
        this.participantRepository = participantRepository;
        this.accountGateway = accountGateway;
    }

    public void execute(String slug, ParticipantStatus status) {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        Activity activity = activityRepository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException("activity " + slug));

        if (activity.getCapacity() != null && activity.getParticipantCount() >= activity.getCapacity()) {
            throw new IllegalStateException("Activity is at full capacity");
        }

        var existing = participantRepository.findByActivityIdAndAccountId(activity.getId(), accountId);
        if (existing.isPresent()) {
            // Update status
            ActivityParticipant p = existing.get();
            p.setStatus(status != null ? status : ParticipantStatus.INTERESTED);
            participantRepository.save(p);
            return;
        }

        ActivityParticipant participant = ActivityParticipant.builder()
                .activityId(activity.getId())
                .accountId(accountId)
                .status(status != null ? status : ParticipantStatus.INTERESTED)
                .joinedAt(Instant.now())
                .build();

        participantRepository.save(participant);

        activity.setParticipantCount(participantRepository.countByActivityId(activity.getId()));
        activityRepository.save(activity);
    }
}
