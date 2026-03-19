package com.wheres.api.post.infrastructure.persistence;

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

public interface SpringDataPostRepository extends JpaRepository<PostEntity, UUID> {

    @EntityGraph(attributePaths = {"photos", "mentions", "ownerAlias", "addressEntity", "placeEntity"})
    Optional<PostEntity> findBySlug(String slug);

    Page<PostEntity> findByOwnerAccountIdOrderByCreatedAtDesc(UUID ownerAccountId, Pageable pageable);

    @Query("SELECT p FROM PostEntity p WHERE p.ownerAlias.aliasName = :aliasName "
            + "AND p.status = 'ACTIVE' ORDER BY p.createdAt DESC")
    Page<PostEntity> findActiveByOwnerAliasName(@Param("aliasName") String aliasName, Pageable pageable);

    @Query("SELECT p FROM PostEntity p WHERE p.ownerAlias.aliasName IN :aliasNames "
            + "AND p.status = 'ACTIVE' ORDER BY p.createdAt DESC")
    List<PostEntity> findActiveByOwnerAliasNameIn(
            @Param("aliasNames") Set<String> aliasNames, Pageable pageable);

    @Query(nativeQuery = true, value = """
            SELECT p.* FROM posts p
            LEFT JOIN addresses ad ON ad.id = p.address_id
            LEFT JOIN places    pl ON pl.id = p.place_id
            LEFT JOIN addresses pa ON pa.id = pl.address_id
            WHERE p.status = 'ACTIVE'
              AND p.audience_type = 'NEIGHBORHOOD'
              AND COALESCE(ad.latitude, pa.latitude) IS NOT NULL
              AND COALESCE(ad.longitude, pa.longitude) IS NOT NULL
              AND p.created_at >= DATEADD('DAY', -:maxAgeDays, CURRENT_TIMESTAMP)
              AND (
                6371 * ACOS(
                  LEAST(1.0, GREATEST(-1.0,
                    COS(RADIANS(:lat)) * COS(RADIANS(COALESCE(ad.latitude, pa.latitude)))
                    * COS(RADIANS(COALESCE(ad.longitude, pa.longitude)) - RADIANS(:lon))
                    + SIN(RADIANS(:lat)) * SIN(RADIANS(COALESCE(ad.latitude, pa.latitude)))
                  ))
                )
              ) <= :radiusKm
            ORDER BY p.created_at DESC
            """)
    List<PostEntity> findNearbyActive(
            @Param("lat") double lat,
            @Param("lon") double lon,
            @Param("radiusKm") double radiusKm,
            @Param("maxAgeDays") int maxAgeDays,
            Pageable pageable);
}
