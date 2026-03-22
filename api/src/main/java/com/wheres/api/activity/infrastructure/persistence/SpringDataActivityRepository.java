package com.wheres.api.activity.infrastructure.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface SpringDataActivityRepository extends JpaRepository<ActivityEntity, UUID> {

    @EntityGraph(attributePaths = {"schedules", "ownerAlias", "placeEntity", "addressEntity", "categoryEntity"})
    Optional<ActivityEntity> findBySlug(String slug);

    @Query("SELECT a.id FROM ActivityEntity a WHERE a.slug = :slug")
    Optional<UUID> findIdBySlug(@Param("slug") String slug);

    Page<ActivityEntity> findByOwnerAccountIdOrderByNextOccurrenceAsc(UUID ownerAccountId, Pageable pageable);

    @Query("SELECT a FROM ActivityEntity a WHERE a.placeEntity.aliasEntity.aliasName = :placeAliasName "
            + "AND a.status = 'ACTIVE' ORDER BY a.nextOccurrence ASC")
    Page<ActivityEntity> findByPlaceAliasName(@Param("placeAliasName") String placeAliasName, Pageable pageable);

    @Query("SELECT a FROM ActivityEntity a WHERE a.ownerAlias.aliasName = :ownerAliasName "
            + "AND a.status = 'ACTIVE' ORDER BY a.nextOccurrence ASC")
    Page<ActivityEntity> findByOwnerAliasName(@Param("ownerAliasName") String ownerAliasName, Pageable pageable);

    @Query("SELECT a FROM ActivityEntity a WHERE a.ownerAlias.aliasName IN :aliasNames "
            + "AND a.status = 'ACTIVE' ORDER BY a.nextOccurrence ASC")
    List<ActivityEntity> findActiveByOwnerAliasNameIn(
            @Param("aliasNames") Set<String> aliasNames, Pageable pageable);

    /**
     * Finds active activities within a geographic radius using the Haversine formula.
     * Supports activities linked to a Place (place_id → address) OR directly to an Address (address_id).
     */
    @Query(nativeQuery = true, value = """
            SELECT act.* FROM activities act
            LEFT JOIN places pl ON pl.id = act.place_id
            LEFT JOIN addresses pa ON pa.id = COALESCE(pl.address_id, act.address_id)
            WHERE act.status = 'ACTIVE'
              AND pa.latitude IS NOT NULL
              AND pa.longitude IS NOT NULL
              AND (
                6371 * ACOS(
                  LEAST(1.0, GREATEST(-1.0,
                    COS(RADIANS(:lat)) * COS(RADIANS(pa.latitude))
                    * COS(RADIANS(pa.longitude) - RADIANS(:lon))
                    + SIN(RADIANS(:lat)) * SIN(RADIANS(pa.latitude))
                  ))
                )
              ) <= :radiusKm
            ORDER BY act.next_occurrence ASC
            """)
    List<ActivityEntity> findNearbyActive(
            @Param("lat") double lat,
            @Param("lon") double lon,
            @Param("radiusKm") double radiusKm,
            Pageable pageable);

    /**
     * Finds active activities within a bounding box (for map viewport).
     */
    @Query(nativeQuery = true, value = """
            SELECT act.* FROM activities act
            LEFT JOIN places pl ON pl.id = act.place_id
            LEFT JOIN addresses pa ON pa.id = COALESCE(pl.address_id, act.address_id)
            WHERE act.status = 'ACTIVE'
              AND pa.latitude IS NOT NULL
              AND pa.longitude IS NOT NULL
              AND pa.latitude BETWEEN :swLat AND :neLat
              AND pa.longitude BETWEEN :swLon AND :neLon
            ORDER BY act.next_occurrence ASC
            """)
    List<ActivityEntity> findWithinBounds(
            @Param("swLat") double swLat,
            @Param("swLon") double swLon,
            @Param("neLat") double neLat,
            @Param("neLon") double neLon,
            Pageable pageable);
}
