package com.wheres.api.neighborhoodAlert.infrastructure.persistence;

import com.wheres.api.neighborhoodAlert.domain.model.AlertStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataNeighborhoodAlertRepository extends JpaRepository<NeighborhoodAlertEntity, UUID> {

    Optional<NeighborhoodAlertEntity> findBySlug(String slug);

    List<NeighborhoodAlertEntity> findByCreatorAccountIdOrderByCreatedAtDesc(UUID creatorAccountId);

    /**
     * Nearby active alerts using Haversine formula.
     */
    @Query(nativeQuery = true, value = """
            SELECT * FROM neighborhood_alerts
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
    List<NeighborhoodAlertEntity> findNearbyActive(
            @Param("lat") double lat,
            @Param("lon") double lon,
            @Param("radiusKm") double radiusKm,
            @Param("limit") int limit);

    @Modifying
    @Query("UPDATE NeighborhoodAlertEntity a SET a.status = :status WHERE a.expiresAt <= :now AND a.status = 'ACTIVE'")
    int expireOlderThan(@Param("now") Instant now, @Param("status") AlertStatus status);

    /**
     * Finds active, non-expired alerts within a bounding box (for map viewport).
     */
    @Query(nativeQuery = true, value = """
            SELECT * FROM neighborhood_alerts
            WHERE status = 'ACTIVE'
              AND expires_at > CURRENT_TIMESTAMP
              AND latitude BETWEEN :swLat AND :neLat
              AND longitude BETWEEN :swLon AND :neLon
            ORDER BY created_at DESC
            """)
    List<NeighborhoodAlertEntity> findWithinBounds(
            @Param("swLat") double swLat,
            @Param("swLon") double swLon,
            @Param("neLat") double neLat,
            @Param("neLon") double neLon,
            Pageable pageable);
}
