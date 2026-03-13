package com.wheres.api.review.infrastructure.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface SpringDataReviewRepository extends JpaRepository<ReviewEntity, UUID>, JpaSpecificationExecutor<ReviewEntity> {

    @Query("SELECT r FROM PlaceEntity p JOIN p.reviewSummary.reviewEntities r WHERE p.aliasEntity.aliasName = :aliasName AND (:rating IS NULL OR FUNCTION('round', r.rating) = :rating)")
    Page<ReviewEntity> findByPlaceAliasName(@Param("aliasName") String aliasName, @Param("rating") Integer rating, Pageable pageable);

    @Query("SELECT r FROM ServiceEntity s JOIN s.reviewSummary.reviewEntities r WHERE s.slug = :slug AND (:rating IS NULL OR FUNCTION('round', r.rating) = :rating)")
    Page<ReviewEntity> findByServiceSlug(@Param("slug") String slug, @Param("rating") Integer rating, Pageable pageable);

    @Query("SELECT r FROM ServiceProviderEntity p JOIN p.reviewSummary.reviewEntities r WHERE p.aliasEntity.aliasName = :aliasName AND (:rating IS NULL OR FUNCTION('round', r.rating) = :rating)")
    Page<ReviewEntity> findByServiceProviderAliasName(@Param("aliasName") String aliasName, @Param("rating") Integer rating, Pageable pageable);

    @Query("""
            SELECT r FROM ReviewEntity r
            JOIN FETCH r.personEntity p
            JOIN FETCH p.aliasEntity
            WHERE p.aliasEntity.aliasName IN :aliasNames
            AND r.reviewedEntitySlug IS NOT NULL
            """)
    List<ReviewEntity> findByReviewerAliasNames(@Param("aliasNames") Set<String> aliasNames, Pageable pageable);
}
