package com.wheres.api.ingestion.domain.entity;

import com.wheres.api.ingestion.domain.model.DataSource;
import com.wheres.api.ingestion.domain.model.IngestionStatus;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "source", "externalId"})
public class IngestedRecord {
    private UUID id;
    private DataSource source;
    private String externalId;
    private String entityType;
    private UUID entityId;
    private IngestionStatus status;
    private double confidenceScore;
    private Instant lastVerifiedAt;
    private Instant ingestedAt;
    private Instant updatedAt;
    private String rawDataHash;
}
