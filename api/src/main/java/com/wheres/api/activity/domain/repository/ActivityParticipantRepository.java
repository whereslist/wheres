package com.wheres.api.activity.domain.repository;

import com.wheres.api.activity.domain.entity.ActivityParticipant;

import java.util.Optional;
import java.util.UUID;

public interface ActivityParticipantRepository {

    ActivityParticipant save(ActivityParticipant participant);

    Optional<ActivityParticipant> findByActivityIdAndAccountId(UUID activityId, UUID accountId);

    void delete(ActivityParticipant participant);

    int countByActivityId(UUID activityId);
}
