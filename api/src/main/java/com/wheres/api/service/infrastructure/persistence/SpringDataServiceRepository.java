package com.wheres.api.service.infrastructure.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface SpringDataServiceRepository extends JpaRepository<ServiceEntity, UUID> {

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
}
