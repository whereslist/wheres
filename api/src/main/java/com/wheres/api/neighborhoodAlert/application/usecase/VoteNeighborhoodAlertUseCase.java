package com.wheres.api.neighborhoodAlert.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.neighborhoodAlert.domain.model.AlertStatus;
import com.wheres.api.neighborhoodAlert.domain.model.VoteType;
import com.wheres.api.neighborhoodAlert.infrastructure.persistence.NeighborhoodAlertEntity;
import com.wheres.api.neighborhoodAlert.infrastructure.persistence.NeighborhoodAlertVoteEntity;
import com.wheres.api.neighborhoodAlert.infrastructure.persistence.SpringDataNeighborhoodAlertRepository;
import com.wheres.api.neighborhoodAlert.infrastructure.persistence.SpringDataNeighborhoodAlertVoteRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Waze-like voting: CONFIRM keeps the alert alive, DISMISS moves toward auto-dismissal.
 *
 * <ul>
 *   <li>Each user votes at most once per alert.</li>
 *   <li>CONFIRM vote extends expiresAt by 15 min (capped at 2× original TTL).</li>
 *   <li>When dismissCount >= 5 AND dismissCount > confirmCount * 2 → status = DISMISSED.</li>
 * </ul>
 */
@Service
public class VoteNeighborhoodAlertUseCase {

    private static final int DISMISS_THRESHOLD = 5;
    private static final long CONFIRM_EXTENSION_MINUTES = 15;

    private final SpringDataNeighborhoodAlertRepository alertRepository;
    private final SpringDataNeighborhoodAlertVoteRepository voteRepository;
    private final AccountGateway accountGateway;

    public VoteNeighborhoodAlertUseCase(SpringDataNeighborhoodAlertRepository alertRepository,
                                     SpringDataNeighborhoodAlertVoteRepository voteRepository,
                                     AccountGateway accountGateway) {
        this.alertRepository = alertRepository;
        this.voteRepository = voteRepository;
        this.accountGateway = accountGateway;
    }

    @Transactional
    public void execute(String slug, VoteType voteType) {
        var accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        NeighborhoodAlertEntity alert = alertRepository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException("Alert not found: " + slug));

        if (alert.getStatus() != AlertStatus.ACTIVE) {
            throw new IllegalStateException("Cannot vote on an inactive alert");
        }

        if (alert.getCreatorAccountId().equals(accountId)) {
            throw new IllegalArgumentException("Cannot vote on your own alert");
        }

        if (voteRepository.existsByAlertIdAndVoterAccountId(alert.getId(), accountId)) {
            throw new IllegalStateException("Already voted on this alert");
        }

        // Record vote
        NeighborhoodAlertVoteEntity vote = new NeighborhoodAlertVoteEntity();
        vote.setAlertId(alert.getId());
        vote.setVoterAccountId(accountId);
        vote.setVoteType(voteType);
        vote.setCreatedAt(Instant.now());
        voteRepository.save(vote);

        // Apply voting rules
        if (voteType == VoteType.CONFIRM) {
            alert.setConfirmCount(alert.getConfirmCount() + 1);
            // Extend TTL by 15 min (cap will be enforced on read — not stored as absolute cap here)
            alert.setExpiresAt(alert.getExpiresAt().plusSeconds(CONFIRM_EXTENSION_MINUTES * 60));
        } else {
            alert.setDismissCount(alert.getDismissCount() + 1);
            // Auto-dismiss if threshold reached
            if (alert.getDismissCount() >= DISMISS_THRESHOLD
                    && alert.getDismissCount() > alert.getConfirmCount() * 2) {
                alert.setStatus(AlertStatus.DISMISSED);
            }
        }

        alertRepository.save(alert);
    }
}
