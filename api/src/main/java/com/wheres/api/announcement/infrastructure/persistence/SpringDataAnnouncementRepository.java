package com.wheres.api.announcement.infrastructure.persistence;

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

public interface SpringDataAnnouncementRepository extends JpaRepository<AnnouncementEntity, UUID> {

    @EntityGraph(attributePaths = {"photos", "ownerAlias", "addressEntity", "placeEntity"})
    Optional<AnnouncementEntity> findBySlug(String slug);

    Page<AnnouncementEntity> findByOwnerAlias_AliasNameAndListedOnProfileTrueOrderByCreatedAtDesc(
            String ownerAliasName, Pageable pageable);

    Page<AnnouncementEntity> findByOwnerAccountIdOrderByCreatedAtDesc(UUID ownerAccountId, Pageable pageable);

    @Query("SELECT a FROM AnnouncementEntity a WHERE a.listedOnProfile = true AND a.status = 'ACTIVE' ORDER BY a.createdAt DESC")
    Page<AnnouncementEntity> findAllActive(Pageable pageable);

    @Query("SELECT a FROM AnnouncementEntity a WHERE a.listedOnProfile = true AND a.status = 'ACTIVE' AND (LOWER(a.title) LIKE LOWER(CONCAT('%', :q, '%')) OR LOWER(a.description) LIKE LOWER(CONCAT('%', :q, '%'))) ORDER BY a.createdAt DESC")
    Page<AnnouncementEntity> findAllActiveByQuery(@Param("q") String query, Pageable pageable);

    @Query("SELECT a FROM AnnouncementEntity a WHERE a.ownerAlias.aliasName IN :aliasNames "
            + "AND a.listedOnProfile = true AND a.status = 'ACTIVE' ORDER BY a.createdAt DESC")
    List<AnnouncementEntity> findActiveListedByOwnerAliasNameIn(
            @Param("aliasNames") Set<String> aliasNames, Pageable pageable);

    /**
     * Neighborhood feed: finds active announcements within a geographic radius using the Haversine formula.
     * Falls back to the announcement's place address when the announcement has no direct address.
     */
    @Query(nativeQuery = true, value = """
            SELECT a.* FROM announcements a
            LEFT JOIN addresses ad ON ad.id = a.address_id
            LEFT JOIN places    pl ON pl.id = a.place_id
            LEFT JOIN addresses pa ON pa.id = pl.address_id
            WHERE a.listed_on_profile = true
              AND a.status = 'ACTIVE'
              AND COALESCE(ad.latitude, pa.latitude) IS NOT NULL
              AND COALESCE(ad.longitude, pa.longitude) IS NOT NULL
              AND a.created_at >= DATEADD('DAY', -:maxAgeDays, CURRENT_TIMESTAMP)
              AND (
                6371 * ACOS(
                  LEAST(1.0, GREATEST(-1.0,
                    COS(RADIANS(:lat)) * COS(RADIANS(COALESCE(ad.latitude, pa.latitude)))
                    * COS(RADIANS(COALESCE(ad.longitude, pa.longitude)) - RADIANS(:lon))
                    + SIN(RADIANS(:lat)) * SIN(RADIANS(COALESCE(ad.latitude, pa.latitude)))
                  ))
                )
              ) <= :radiusKm
            ORDER BY a.created_at DESC
            """)
    List<AnnouncementEntity> findNearbyActive(
            @Param("lat") double lat,
            @Param("lon") double lon,
            @Param("radiusKm") double radiusKm,
            @Param("maxAgeDays") int maxAgeDays,
            Pageable pageable);
}
