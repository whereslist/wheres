package com.wheres.api.activity.domain.entity;

import com.wheres.api.activity.domain.model.ParticipantStatus;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class ActivityParticipant {

    private UUID id;
    private UUID activityId;
    private UUID accountId;
    private ParticipantStatus status;
    private Instant joinedAt;
}
