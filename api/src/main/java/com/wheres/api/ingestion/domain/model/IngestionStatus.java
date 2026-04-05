package com.wheres.api.ingestion.domain.model;

/**
 * Tracks the lifecycle of an ingested record.
 */
public enum IngestionStatus {
    PENDING,
    MAPPED,
    INDEXED,
    FAILED,
    DUPLICATE
}
