package com.wheres.api.communityAlert.infrastructure.persistence;

import com.wheres.api.communityAlert.domain.model.AlertStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataCommunityAlertRepository extends JpaRepository<CommunityAlertEntity, UUID> {

    Optional<CommunityAlertEntity> findBySlug(String slug);

    List<CommunityAlertEntity> findByCreatorAccountIdOrderByCreatedAtDesc(UUID creatorAccountId);

    /**
     * Nearby active alerts using Haversine formula.
     */
    @Query(nativeQuery = true, value = """
            SELECT * FROM community_alerts
            WHERE status = 'ACTIVE'
              AND expires_at > CURRENT_TIMESTAMP
              AND (
                6371 * ACOS(
                  LEAST(1.0, GREATEST(-1.0,
                    COS(RADIANS(:lat)) * COS(RADIANS(latitude))
                    * COS(RADIANS(longitude) - RADIANS(:lon))
                    + SIN(RADIANS(:lat)) * SIN(RADIANS(latitude))
                  ))
                )
              ) <= :radiusKm
            ORDER BY created_at DESC
            LIMIT :limit
            """)
    List<CommunityAlertEntity> findNearbyActive(
            @Param("lat") double lat,
            @Param("lon") double lon,
            @Param("radiusKm") double radiusKm,
            @Param("limit") int limit);

    @Modifying
    @Query("UPDATE CommunityAlertEntity a SET a.status = :status WHERE a.expiresAt <= :now AND a.status = 'ACTIVE'")
    int expireOlderThan(@Param("now") Instant now, @Param("status") AlertStatus status);
}
