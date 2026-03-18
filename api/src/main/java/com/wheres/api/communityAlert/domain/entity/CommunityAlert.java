package com.wheres.api.communityAlert.domain.entity;

import com.wheres.api.communityAlert.domain.model.AlertCategory;
import com.wheres.api.communityAlert.domain.model.AlertStatus;
import com.wheres.api.communityAlert.domain.model.CommunityAlertType;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "type", "status"})
public class CommunityAlert {

    private UUID id;
    private String slug;
    private UUID creatorAccountId;

    private CommunityAlertType type;
    private AlertCategory category;

    private String description;
    private String photoUrl;

    private BigDecimal latitude;
    private BigDecimal longitude;
    private String locationLabel;

    private AlertStatus status;

    private int confirmCount;
    private int dismissCount;

    private Instant expiresAt;
    private Instant createdAt;
}
