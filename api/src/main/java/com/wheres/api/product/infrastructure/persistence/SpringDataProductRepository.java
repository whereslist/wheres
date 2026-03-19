package com.wheres.api.product.infrastructure.persistence;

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

public interface SpringDataProductRepository extends JpaRepository<ProductEntity, UUID>, JpaSpecificationExecutor<ProductEntity> {

    @EntityGraph(attributePaths = {"photos", "ownerAlias", "addressEntity", "placeEntity"})
    Optional<ProductEntity> findBySlug(String slug);

    Page<ProductEntity> findByOwnerAlias_AliasNameAndListedOnProfileTrueOrderByCreatedAtDesc(
            String ownerAliasName, Pageable pageable);

    Page<ProductEntity> findByOwnerAccountIdOrderByCreatedAtDesc(UUID ownerAccountId, Pageable pageable);

    @Query("SELECT p FROM ProductEntity p WHERE p.listedOnProfile = true AND p.status = 'ACTIVE' ORDER BY p.createdAt DESC")
    Page<ProductEntity> findAllActive(Pageable pageable);

    @Query("SELECT p FROM ProductEntity p WHERE p.listedOnProfile = true AND p.status = 'ACTIVE' AND (LOWER(p.title) LIKE LOWER(CONCAT('%', :q, '%')) OR LOWER(p.description) LIKE LOWER(CONCAT('%', :q, '%'))) ORDER BY p.createdAt DESC")
    Page<ProductEntity> findAllActiveByQuery(@Param("q") String query, Pageable pageable);

    @Query("SELECT p FROM ProductEntity p WHERE p.ownerAlias.aliasName IN :aliasNames "
            + "AND p.listedOnProfile = true AND p.status = 'ACTIVE' ORDER BY p.createdAt DESC")
    List<ProductEntity> findActiveListedByOwnerAliasNameIn(
            @Param("aliasNames") Set<String> aliasNames, Pageable pageable);

    /**
     * Neighborhood feed: finds active products within a geographic radius using the Haversine formula.
     * Falls back to the product's place address when the product has no direct address.
     */
    @Query(nativeQuery = true, value = """
            SELECT p.* FROM products p
            LEFT JOIN addresses a  ON a.id = p.address_id
            LEFT JOIN places    pl ON pl.id = p.place_id
            LEFT JOIN addresses pa ON pa.id = pl.address_id
            WHERE p.listed_on_profile = true
              AND p.status = 'ACTIVE'
              AND COALESCE(a.latitude, pa.latitude) IS NOT NULL
              AND COALESCE(a.longitude, pa.longitude) IS NOT NULL
              AND p.created_at >= DATEADD('DAY', -:maxAgeDays, CURRENT_TIMESTAMP)
              AND (
                6371 * ACOS(
                  LEAST(1.0, GREATEST(-1.0,
                    COS(RADIANS(:lat)) * COS(RADIANS(COALESCE(a.latitude, pa.latitude)))
                    * COS(RADIANS(COALESCE(a.longitude, pa.longitude)) - RADIANS(:lon))
                    + SIN(RADIANS(:lat)) * SIN(RADIANS(COALESCE(a.latitude, pa.latitude)))
                  ))
                )
              ) <= :radiusKm
            ORDER BY p.created_at DESC
            """)
    List<ProductEntity> findNearbyActive(
            @Param("lat") double lat,
            @Param("lon") double lon,
            @Param("radiusKm") double radiusKm,
            @Param("maxAgeDays") int maxAgeDays,
            Pageable pageable);
}
