package com.wheres.api.event.infrastructure.persistence;

import com.wheres.api.event.domain.model.EventStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Spring Data JPA repository for EventEntity.
 */
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SpringDataEventRepository extends JpaRepository<EventEntity, UUID>, JpaSpecificationExecutor<EventEntity> {

    @Query(
            "SELECT e FROM EventEntity e "
                    + "JOIN FETCH e.aliasEntity a "
                    + "LEFT JOIN FETCH e.placeEntity p "
                    + "LEFT JOIN FETCH p.addressEntity pa "
                    + "LEFT JOIN FETCH pa.streetEntity ps "
                    + "LEFT JOIN FETCH ps.cityEntity psc "
                    + "LEFT JOIN FETCH psc.regionEntity pscr "
                    + "LEFT JOIN FETCH e.addressEntity ae "
                    + "LEFT JOIN FETCH ae.countryEntity ac "
                    + "LEFT JOIN FETCH ae.regionEntity ar "
                    + "LEFT JOIN FETCH ae.streetEntity ast "
                    + "LEFT JOIN FETCH ast.cityEntity astc "
                    + "LEFT JOIN FETCH astc.regionEntity astr "
                    + "LEFT JOIN FETCH pa.countryEntity pc "
                    + "LEFT JOIN FETCH pa.regionEntity pr "
                    + "WHERE a.aliasName = :aliasName"
    )
    Optional<EventEntity> findByAliasName(@Param("aliasName") String aliasName);

    @Query(
            "SELECT e.id FROM EventEntity e "
                    + "JOIN e.aliasEntity a "
                    + "WHERE a.aliasName = :aliasName"
    )
    Optional<UUID> findIdByAliasEntity_AliasName(@Param("aliasName") String aliasName);

    @Query(
            "SELECT e FROM EventEntity e "
                    + "WHERE (e.endDate IS NULL OR e.endDate > CURRENT_TIMESTAMP) "
                    + "AND e.status = 'PUBLISHED' "
                    + "ORDER BY e.startDate ASC"
    )
    List<EventEntity> findAllActiveEvents();

    List<EventEntity> findByStatus(EventStatus status);

    @Query(
            "SELECT e FROM EventEntity e "
                    + "WHERE e.placeEntity.id = :placeId "
                    + "ORDER BY e.startDate ASC"
    )
    List<EventEntity> findByPlaceId(@Param("placeId") UUID placeId);

    @Query(
            "SELECT e FROM EventEntity e "
                    + "WHERE e.startDate > :afterDate "
                    + "AND e.status IN ('PUBLISHED', 'DRAFT') "
                    + "ORDER BY e.startDate ASC"
    )
    List<EventEntity> findUpcomingEvents(@Param("afterDate") LocalDateTime afterDate);

    @Query(
            "SELECT e FROM EventEntity e "
                    + "WHERE e.ownerAccountId = :ownerAccountId "
                    + "ORDER BY e.startDate DESC"
    )
    List<EventEntity> findByOwnerAccountId(@Param("ownerAccountId") UUID ownerAccountId);

    Page<EventEntity> findByOwnerAccountIdOrderByStartDateDesc(@Param("ownerAccountId") UUID ownerAccountId, Pageable pageable);

    Page<EventEntity> findByOwnerAlias_AliasNameAndListedOnProfileTrueOrderByStartDateDesc(@Param("ownerAliasName") String ownerAliasName, Pageable pageable);

    /**
     * Batch-fetches events by alias name, loading full address/place chains
     * needed for timezone resolution and address display in schedule item cards.
     * Uses DISTINCT to avoid duplicates from multiple JOIN FETCH paths.
     */
    @Query(
            "SELECT DISTINCT e FROM EventEntity e "
                    + "JOIN FETCH e.aliasEntity a "
                    + "LEFT JOIN FETCH e.placeEntity p "
                    + "LEFT JOIN FETCH p.addressEntity pa "
                    + "LEFT JOIN FETCH pa.streetEntity ps "
                    + "LEFT JOIN FETCH ps.cityEntity psc "
                    + "LEFT JOIN FETCH psc.regionEntity pscr "
                    + "LEFT JOIN FETCH e.addressEntity ae "
                    + "LEFT JOIN FETCH ae.countryEntity ac "
                    + "LEFT JOIN FETCH ae.regionEntity ar "
                    + "LEFT JOIN FETCH ae.streetEntity ast "
                    + "LEFT JOIN FETCH ast.cityEntity astc "
                    + "LEFT JOIN FETCH astc.regionEntity astr "
                    + "LEFT JOIN FETCH pa.countryEntity pc "
                    + "LEFT JOIN FETCH pa.regionEntity pr "
                    + "WHERE a.aliasName IN :aliasNames"
    )
    List<EventEntity> findAllByAliasNameIn(@Param("aliasNames") Collection<String> aliasNames);

    /**
     * Returns approved child events for the given parent alias, ordered by start date.
     */
    @Query(
            "SELECT e FROM EventEntity e "
                    + "JOIN FETCH e.aliasEntity a "
                    + "WHERE e.parentAliasName = :parentAliasName "
                    + "AND e.parentApproved = true "
                    + "ORDER BY e.startDate ASC"
    )
    List<EventEntity> findApprovedChildEvents(@Param("parentAliasName") String parentAliasName);

    /**
     * Returns all events where the given account ID appears in the confirmed participants set,
     * ordered by start date ascending (upcoming first).
     */
    @Query(
            "SELECT DISTINCT e FROM EventEntity e "
                    + "JOIN FETCH e.aliasEntity a "
                    + "LEFT JOIN FETCH e.placeEntity p "
                    + "LEFT JOIN FETCH p.addressEntity pa "
                    + "LEFT JOIN FETCH pa.streetEntity ps "
                    + "LEFT JOIN FETCH ps.cityEntity psc "
                    + "LEFT JOIN FETCH psc.regionEntity pscr "
                    + "LEFT JOIN FETCH e.addressEntity ae "
                    + "LEFT JOIN FETCH ae.countryEntity ac "
                    + "LEFT JOIN FETCH ae.regionEntity ar "
                    + "LEFT JOIN FETCH pa.countryEntity pc "
                    + "LEFT JOIN FETCH pa.regionEntity pr "
                    + "WHERE :accountId MEMBER OF e.confirmedParticipantsIds "
                    + "ORDER BY e.startDate ASC"
    )
    List<EventEntity> findByConfirmedParticipant(@Param("accountId") UUID accountId);

    @Query(
            "SELECT DISTINCT e FROM EventEntity e "
                    + "JOIN FETCH e.aliasEntity a "
                    + "LEFT JOIN FETCH e.placeEntity p "
                    + "LEFT JOIN FETCH p.addressEntity pa "
                    + "LEFT JOIN FETCH pa.streetEntity ps "
                    + "LEFT JOIN FETCH ps.cityEntity psc "
                    + "LEFT JOIN FETCH psc.regionEntity pscr "
                    + "LEFT JOIN FETCH e.addressEntity ae "
                    + "LEFT JOIN FETCH ae.countryEntity ac "
                    + "LEFT JOIN FETCH ae.regionEntity ar "
                    + "LEFT JOIN FETCH pa.countryEntity pc "
                    + "LEFT JOIN FETCH pa.regionEntity pr "
                    + "WHERE :accountId MEMBER OF e.confirmedParticipantsIds "
                    + "AND e.startDate >= :cutoff "
                    + "ORDER BY e.startDate ASC"
    )
    List<EventEntity> findUpcomingByConfirmedParticipant(
            @Param("accountId") UUID accountId,
            @Param("cutoff") LocalDateTime cutoff);

    @Query(
            "SELECT DISTINCT e FROM EventEntity e "
                    + "JOIN FETCH e.aliasEntity a "
                    + "LEFT JOIN FETCH e.placeEntity p "
                    + "LEFT JOIN FETCH p.addressEntity pa "
                    + "LEFT JOIN FETCH pa.streetEntity ps "
                    + "LEFT JOIN FETCH ps.cityEntity psc "
                    + "LEFT JOIN FETCH psc.regionEntity pscr "
                    + "LEFT JOIN FETCH e.addressEntity ae "
                    + "LEFT JOIN FETCH ae.countryEntity ac "
                    + "LEFT JOIN FETCH ae.regionEntity ar "
                    + "LEFT JOIN FETCH pa.countryEntity pc "
                    + "LEFT JOIN FETCH pa.regionEntity pr "
                    + "WHERE :accountId MEMBER OF e.confirmedParticipantsIds "
                    + "AND e.startDate < :cutoff "
                    + "ORDER BY e.startDate DESC"
    )
    List<EventEntity> findPastByConfirmedParticipant(
            @Param("accountId") UUID accountId,
            @Param("cutoff") LocalDateTime cutoff);

    @Query("SELECT e.aliasEntity.aliasName FROM EventEntity e WHERE e.id = :id")
    Optional<String> findAliasNameById(@Param("id") UUID id);

    @Query("SELECT e FROM EventEntity e JOIN FETCH e.aliasEntity a "
            + "WHERE a.aliasName IN :aliasNames AND e.status IN ('PUBLISHED', 'ONGOING') "
            + "ORDER BY e.startDate ASC")
    List<EventEntity> findPublishedOrOngoingByAliasNameIn(
            @Param("aliasNames") Set<String> aliasNames, Pageable pageable);

    @Query("SELECT e.profile.photoUrl FROM EventEntity e JOIN e.aliasEntity a WHERE a.aliasName = :aliasName")
    Optional<String> findPhotoUrlByAliasName(@Param("aliasName") String aliasName);

    @Query("SELECT a.aliasName, e.profile.photoUrl FROM EventEntity e JOIN e.aliasEntity a WHERE a.aliasName IN :aliasNames")
    List<Object[]> findPhotoUrlsByAliasNameIn(@Param("aliasNames") Collection<String> aliasNames);

    /**
     * Neighborhood feed: finds published/ongoing events within a geographic radius using the Haversine formula.
     * Falls back to the event's place address when the event has no direct address.
     */
    @Query(nativeQuery = true, value = """
            SELECT e.* FROM events e
            LEFT JOIN addresses a  ON a.id = e.address_id
            LEFT JOIN places    pl ON pl.id = e.place_id
            LEFT JOIN addresses pa ON pa.id = pl.address_id
            WHERE e.status IN ('PUBLISHED', 'ONGOING')
              AND COALESCE(a.latitude, pa.latitude) IS NOT NULL
              AND COALESCE(a.longitude, pa.longitude) IS NOT NULL
              AND (e.start_date >= DATEADD('DAY', -:maxAgeDays, CURRENT_TIMESTAMP)
                   OR e.end_date IS NULL
                   OR e.end_date >= CURRENT_TIMESTAMP)
              AND (
                6371 * ACOS(
                  LEAST(1.0, GREATEST(-1.0,
                    COS(RADIANS(:lat)) * COS(RADIANS(COALESCE(a.latitude, pa.latitude)))
                    * COS(RADIANS(COALESCE(a.longitude, pa.longitude)) - RADIANS(:lon))
                    + SIN(RADIANS(:lat)) * SIN(RADIANS(COALESCE(a.latitude, pa.latitude)))
                  ))
                )
              ) <= :radiusKm
            ORDER BY e.start_date ASC
            """)
    List<EventEntity> findNearbyPublished(
            @Param("lat") double lat,
            @Param("lon") double lon,
            @Param("radiusKm") double radiusKm,
            @Param("maxAgeDays") int maxAgeDays,
            Pageable pageable);

    /**
     * Finds published/ongoing events within a bounding box (for map viewport).
     * Falls back to the event's place address when the event has no direct address.
     */
    @Query(nativeQuery = true, value = """
            SELECT e.* FROM events e
            LEFT JOIN addresses a  ON a.id = e.address_id
            LEFT JOIN places    pl ON pl.id = e.place_id
            LEFT JOIN addresses pa ON pa.id = pl.address_id
            WHERE e.status IN ('PUBLISHED', 'ONGOING')
              AND COALESCE(a.latitude, pa.latitude) IS NOT NULL
              AND COALESCE(a.longitude, pa.longitude) IS NOT NULL
              AND COALESCE(a.latitude, pa.latitude) BETWEEN :swLat AND :neLat
              AND COALESCE(a.longitude, pa.longitude) BETWEEN :swLon AND :neLon
              AND (e.end_date IS NULL OR e.end_date >= CURRENT_TIMESTAMP)
            ORDER BY e.start_date ASC
            """)
    List<EventEntity> findWithinBounds(
            @Param("swLat") double swLat,
            @Param("swLon") double swLon,
            @Param("neLat") double neLat,
            @Param("neLon") double neLon,
            Pageable pageable);
}
