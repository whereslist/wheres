package com.wheres.api.neighborhoodAlert.infrastructure.persistence;

import com.wheres.api.neighborhoodAlert.domain.model.VoteType;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "neighborhood_alert_votes",
        uniqueConstraints = @UniqueConstraint(columnNames = {"alert_id", "voter_account_id"}),
        indexes = @Index(name = "idx_alert_votes_alert", columnList = "alert_id"))
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
public class NeighborhoodAlertVoteEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "alert_id", nullable = false)
    private UUID alertId;

    @Column(name = "voter_account_id", nullable = false)
    private UUID voterAccountId;

    @Enumerated(EnumType.STRING)
    @Column(name = "vote_type", nullable = false, length = 10)
    private VoteType voteType;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
