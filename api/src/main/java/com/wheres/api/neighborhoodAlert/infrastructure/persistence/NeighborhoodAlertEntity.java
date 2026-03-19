package com.wheres.api.neighborhoodAlert.infrastructure.persistence;

import com.wheres.api.neighborhoodAlert.domain.model.AlertCategory;
import com.wheres.api.neighborhoodAlert.domain.model.AlertStatus;
import com.wheres.api.neighborhoodAlert.domain.model.NeighborhoodAlertType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "neighborhood_alerts", indexes = {
        @Index(name = "idx_neighborhood_alerts_slug",       columnList = "slug"),
        @Index(name = "idx_neighborhood_alerts_status",     columnList = "status, expires_at"),
        @Index(name = "idx_neighborhood_alerts_creator",    columnList = "creator_account_id"),
        @Index(name = "idx_neighborhood_alerts_geo",        columnList = "latitude, longitude")
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class NeighborhoodAlertEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 200)
    private String slug;

    @Column(name = "creator_account_id", nullable = false)
    private UUID creatorAccountId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private NeighborhoodAlertType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AlertCategory category;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "photo_url", length = 500)
    private String photoUrl;

    @Column(nullable = false, precision = 9, scale = 6)
    private BigDecimal latitude;

    @Column(nullable = false, precision = 9, scale = 6)
    private BigDecimal longitude;

    @Column(name = "location_label", length = 255)
    private String locationLabel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private AlertStatus status = AlertStatus.ACTIVE;

    @Column(name = "confirm_count", nullable = false)
    private int confirmCount = 0;

    @Column(name = "dismiss_count", nullable = false)
    private int dismissCount = 0;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
