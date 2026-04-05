package com.wheres.api.ingestion.infrastructure.persistence;

import com.wheres.api.ingestion.domain.entity.IngestedRecord;
import com.wheres.api.ingestion.domain.model.DataSource;
import com.wheres.api.ingestion.domain.repository.IngestedRecordRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaIngestedRecordRepository implements IngestedRecordRepository {

    private final SpringDataIngestedRecordRepository springDataRepository;
    private final IngestedRecordMapper mapper;

    public JpaIngestedRecordRepository(SpringDataIngestedRecordRepository springDataRepository,
                                       IngestedRecordMapper mapper) {
        this.springDataRepository = springDataRepository;
        this.mapper = mapper;
    }

    @Override
    public IngestedRecord save(IngestedRecord record) {
        var entity = mapper.toEntity(record);
        var saved = springDataRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<IngestedRecord> findBySourceAndExternalId(DataSource source, String externalId) {
        return springDataRepository.findBySourceAndExternalId(source, externalId)
                .map(mapper::toDomain);
    }

    @Override
    public boolean existsBySourceAndExternalId(DataSource source, String externalId) {
        return springDataRepository.existsBySourceAndExternalId(source, externalId);
    }

    @Override
    public Optional<IngestedRecord> findByEntityId(UUID entityId) {
        return springDataRepository.findByEntityId(entityId)
                .map(mapper::toDomain);
    }
}
