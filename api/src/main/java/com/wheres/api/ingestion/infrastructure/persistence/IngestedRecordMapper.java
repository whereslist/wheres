package com.wheres.api.ingestion.infrastructure.persistence;

import com.wheres.api.ingestion.domain.entity.IngestedRecord;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface IngestedRecordMapper {
    IngestedRecord toDomain(IngestedRecordEntity entity);
    IngestedRecordEntity toEntity(IngestedRecord record);
}
