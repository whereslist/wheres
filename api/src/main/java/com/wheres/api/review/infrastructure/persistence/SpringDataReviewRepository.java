package com.wheres.api.review.infrastructure.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.UUID;

public interface SpringDataReviewRepository extends JpaRepository<ReviewEntity, UUID> {

    @Query("SELECT r FROM PlaceEntity p JOIN p.reviewSummary.reviewEntities r WHERE p.aliasEntity.aliasName = :aliasName ORDER BY r.createdAt DESC")
    Page<ReviewEntity> findByPlaceAliasName(String aliasName, Pageable pageable);

    @Query("SELECT r FROM ServiceEntity s JOIN s.reviewSummary.reviewEntities r WHERE s.slug = :slug ORDER BY r.createdAt DESC")
    Page<ReviewEntity> findByServiceSlug(String slug, Pageable pageable);
}
