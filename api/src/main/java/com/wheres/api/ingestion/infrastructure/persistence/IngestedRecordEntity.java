package com.wheres.api.ingestion.infrastructure.persistence;

import com.wheres.api.ingestion.domain.model.DataSource;
import com.wheres.api.ingestion.domain.model.IngestionStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "ingested_records",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_ingested_source_external_id",
                columnNames = {"source", "external_id"}
        ),
        indexes = {
                @Index(name = "idx_ingested_entity", columnList = "entity_type, entity_id")
        }
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "source", "externalId"})
public class IngestedRecordEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private DataSource source;

    @Column(name = "external_id", nullable = false)
    private String externalId;

    @Column(name = "entity_type", nullable = false, length = 50)
    private String entityType;

    @Column(name = "entity_id")
    private UUID entityId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private IngestionStatus status;

    @Column(name = "confidence_score")
    private double confidenceScore;

    @Column(name = "last_verified_at")
    private Instant lastVerifiedAt;

    @Column(name = "ingested_at", nullable = false)
    private Instant ingestedAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name = "raw_data_hash", length = 64)
    private String rawDataHash;

    @PrePersist
    protected void onCreate() {
        if (ingestedAt == null) {
            ingestedAt = Instant.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}
