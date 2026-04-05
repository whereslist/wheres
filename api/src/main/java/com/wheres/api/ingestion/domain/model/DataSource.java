package com.wheres.api.ingestion.domain.model;

/**
 * Identifies the origin of automatically ingested data.
 */
public enum DataSource {
    OVERTURE,
    EVENTBRITE,
    GOOGLE_PLACES,
    OSM,
    SCRAPED,
    TIP
}
