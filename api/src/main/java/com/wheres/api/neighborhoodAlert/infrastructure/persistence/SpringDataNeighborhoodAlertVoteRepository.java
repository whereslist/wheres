package com.wheres.api.neighborhoodAlert.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataNeighborhoodAlertVoteRepository extends JpaRepository<NeighborhoodAlertVoteEntity, Long> {

    Optional<NeighborhoodAlertVoteEntity> findByAlertIdAndVoterAccountId(UUID alertId, UUID voterAccountId);

    boolean existsByAlertIdAndVoterAccountId(UUID alertId, UUID voterAccountId);
}
