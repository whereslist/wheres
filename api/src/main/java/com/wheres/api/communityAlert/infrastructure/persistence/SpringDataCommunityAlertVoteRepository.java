package com.wheres.api.communityAlert.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataCommunityAlertVoteRepository extends JpaRepository<CommunityAlertVoteEntity, Long> {

    Optional<CommunityAlertVoteEntity> findByAlertIdAndVoterAccountId(UUID alertId, UUID voterAccountId);

    boolean existsByAlertIdAndVoterAccountId(UUID alertId, UUID voterAccountId);
}
