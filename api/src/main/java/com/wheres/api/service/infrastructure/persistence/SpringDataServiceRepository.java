package com.wheres.api.service.infrastructure.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface SpringDataServiceRepository extends JpaRepository<ServiceEntity, UUID>, JpaSpecificationExecutor<ServiceEntity> {

    @EntityGraph(attributePaths = {"photos", "ownerAlias", "addressEntity", "placeEntity", "categoryEntity"})
    Optional<ServiceEntity> findBySlug(String slug);

    Page<ServiceEntity> findByOwnerAlias_AliasNameAndListedOnProfileTrueOrderByCreatedAtDesc(
            String ownerAliasName, Pageable pageable);

    Page<ServiceEntity> findByOwnerAccountIdOrderByCreatedAtDesc(UUID ownerAccountId, Pageable pageable);

    @Query("SELECT s FROM ServiceEntity s WHERE s.listedOnProfile = true AND s.status = 'ACTIVE' ORDER BY s.createdAt DESC")
    Page<ServiceEntity> findAllActive(Pageable pageable);

    @Query("SELECT s FROM ServiceEntity s WHERE s.listedOnProfile = true AND s.status = 'ACTIVE' AND (LOWER(s.title) LIKE LOWER(CONCAT('%', :q, '%')) OR LOWER(s.description) LIKE LOWER(CONCAT('%', :q, '%'))) ORDER BY s.createdAt DESC")
    Page<ServiceEntity> findAllActiveByQuery(@Param("q") String query, Pageable pageable);

    @Query("SELECT s FROM ServiceEntity s WHERE s.ownerAlias.aliasName IN :aliasNames "
            + "AND s.listedOnProfile = true AND s.status = 'ACTIVE' ORDER BY s.createdAt DESC")
    List<ServiceEntity> findActiveListedByOwnerAliasNameIn(
            @Param("aliasNames") Set<String> aliasNames, Pageable pageable);

    @Query("SELECT sp.url FROM ServicePhotoEntity sp WHERE sp.service.slug = :slug AND sp.displayOrder = 0")
    Optional<String> findFirstPhotoUrlBySlug(@Param("slug") String slug);

    /** Lightweight projection: title + first photo URL for multiple slugs (for feed). */
    @Query("SELECT s.slug, s.title, (SELECT sp.url FROM ServicePhotoEntity sp WHERE sp.service = s AND sp.displayOrder = 0) FROM ServiceEntity s WHERE s.slug IN :slugs")
    List<Object[]> findTitleAndPhotoBySlugIn(@Param("slugs") java.util.Collection<String> slugs);

    /**
     * Community feed: finds active services within a geographic radius using the Haversine formula.
     * Falls back to the service's place address when the service has no direct address.
     */
    @Query("SELECT s FROM ServiceEntity s WHERE s.ownerAlias.aliasName = :aliasName")
    List<ServiceEntity> findAllByOwnerAliasName(@Param("aliasName") String aliasName);

    @Query(nativeQuery = true, value = """
            SELECT s.* FROM services s
            LEFT JOIN addresses a  ON a.id = s.address_id
            LEFT JOIN places    pl ON pl.id = s.place_id
            LEFT JOIN addresses pa ON pa.id = pl.address_id
            WHERE s.listed_on_profile = true
              AND s.status = 'ACTIVE'
              AND COALESCE(a.latitude, pa.latitude) IS NOT NULL
              AND COALESCE(a.longitude, pa.longitude) IS NOT NULL
              AND s.created_at >= DATEADD('DAY', -:maxAgeDays, CURRENT_TIMESTAMP)
              AND (
                6371 * ACOS(
                  LEAST(1.0, GREATEST(-1.0,
                    COS(RADIANS(:lat)) * COS(RADIANS(COALESCE(a.latitude, pa.latitude)))
                    * COS(RADIANS(COALESCE(a.longitude, pa.longitude)) - RADIANS(:lon))
                    + SIN(RADIANS(:lat)) * SIN(RADIANS(COALESCE(a.latitude, pa.latitude)))
                  ))
                )
              ) <= :radiusKm
            ORDER BY s.created_at DESC
            """)
    List<ServiceEntity> findNearbyActive(
            @Param("lat") double lat,
            @Param("lon") double lon,
            @Param("radiusKm") double radiusKm,
            @Param("maxAgeDays") int maxAgeDays,
            Pageable pageable);
}
