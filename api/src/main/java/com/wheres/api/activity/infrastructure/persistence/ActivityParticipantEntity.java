package com.wheres.api.activity.infrastructure.persistence;

import com.wheres.api.activity.domain.model.ParticipantStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "activity_participants", uniqueConstraints = {
        @UniqueConstraint(name = "uk_activity_participant", columnNames = {"activity_id", "account_id"})
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
public class ActivityParticipantEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "activity_id", nullable = false)
    private UUID activityId;

    @Column(name = "account_id", nullable = false)
    private UUID accountId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ParticipantStatus status = ParticipantStatus.INTERESTED;

    @Column(name = "joined_at", nullable = false)
    private Instant joinedAt;
}
