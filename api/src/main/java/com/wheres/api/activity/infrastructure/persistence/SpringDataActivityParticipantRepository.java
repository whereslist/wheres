package com.wheres.api.activity.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataActivityParticipantRepository extends JpaRepository<ActivityParticipantEntity, UUID> {

    Optional<ActivityParticipantEntity> findByActivityIdAndAccountId(UUID activityId, UUID accountId);

    int countByActivityId(UUID activityId);
}
