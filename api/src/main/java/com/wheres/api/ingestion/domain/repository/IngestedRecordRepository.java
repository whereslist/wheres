package com.wheres.api.ingestion.domain.repository;

import com.wheres.api.ingestion.domain.entity.IngestedRecord;
import com.wheres.api.ingestion.domain.model.DataSource;

import java.util.Optional;
import java.util.UUID;

public interface IngestedRecordRepository {
    IngestedRecord save(IngestedRecord record);
    Optional<IngestedRecord> findBySourceAndExternalId(DataSource source, String externalId);
    boolean existsBySourceAndExternalId(DataSource source, String externalId);
    Optional<IngestedRecord> findByEntityId(UUID entityId);
}
