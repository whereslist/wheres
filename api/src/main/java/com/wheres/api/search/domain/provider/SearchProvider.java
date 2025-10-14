package com.wheres.api.search.domain.provider;

import java.util.Map;

/**
 * Defines the contract for a search strategy for a specific Elasticsearch index.
 * Each implementation is responsible for a single document type (e.g., Person, Place).
 *
 * @param <T> The domain entity type handled by this provider.
 */
public interface SearchProvider<T> {

    /**
     * The name of the index handled by this provider.
     *
     * @return The index name (e.g. "persons").
     */
    String getIndexName();

    /**
     * Maps the raw data map (`_source`) from an Elasticsearch hit
     * to the specific domain entity.
     *
     * @param source The map of data returned by Elasticsearch.
     * @return An instance of T.
     */
    T mapToSearchResult(Map<String, Object> source);
}
