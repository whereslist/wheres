package com.wheres.api.ingestion.infrastructure.persistence;

import com.wheres.api.ingestion.domain.model.DataSource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataIngestedRecordRepository extends JpaRepository<IngestedRecordEntity, UUID> {
    Optional<IngestedRecordEntity> findBySourceAndExternalId(DataSource source, String externalId);
    boolean existsBySourceAndExternalId(DataSource source, String externalId);
    Optional<IngestedRecordEntity> findByEntityId(UUID entityId);
    Page<IngestedRecordEntity> findBySource(DataSource source, Pageable pageable);
        Page<IngestedRecordEntity> findBySourceAndEntityTypeStartingWith(DataSource source, String entityTypePrefix, Pageable pageable);
        Page<IngestedRecordEntity> findBySourceAndEntityTypeStartingWithAndExternalIdContainingIgnoreCase(
            DataSource source,
            String entityTypePrefix,
            String externalIdContains,
            Pageable pageable
        );
    Page<IngestedRecordEntity> findAll(Pageable pageable);
    long countBySource(DataSource source);
    long countBySourceAndEntityType(DataSource source, String entityType);
    long countBySourceAndStatus(DataSource source, com.wheres.api.ingestion.domain.model.IngestionStatus status);

    @Query("SELECT DISTINCT ir.entityId FROM IngestedRecordEntity ir WHERE ir.source = :source AND ir.entityType = :entityType AND ir.entityId IS NOT NULL")
    List<UUID> findDistinctEntityIdsBySourceAndEntityType(DataSource source, String entityType);
}
