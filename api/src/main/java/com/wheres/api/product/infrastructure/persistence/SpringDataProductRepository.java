package com.wheres.api.product.infrastructure.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface SpringDataProductRepository extends JpaRepository<ProductEntity, UUID> {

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
}
