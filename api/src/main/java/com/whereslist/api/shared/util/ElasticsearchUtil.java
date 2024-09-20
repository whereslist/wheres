package com.whereslist.api.shared.util;

import co.elastic.clients.elasticsearch._types.query_dsl.Query;

import java.util.function.Supplier;

public class ElasticsearchUtil {

    /**
     * Creates a {@link Supplier} that provides an Elasticsearch {@link Query}
     * for multi-match auto-suggestion. The query searches for the given partial string
     * across multiple fields using the "standard" analyzer.
     *
     * <p>This method is designed to facilitate auto-suggestions by searching
     * across the "name", "description", and "alias" fields. The resulting query
     * can be used to match documents that contain the specified partial string
     * in any of these fields.</p>
     *
     * @param partialString the partial string to search for across the specified fields
     * @return a {@link Supplier} that returns an Elasticsearch {@link Query}
     * configured for multi-match auto-suggestion
     */
    public static Supplier<Query> createSupplierMultiMatchAutoSuggestion(String partialString) {
        return () -> Query.of(q -> q.multiMatch(m -> m
                .query(partialString)
                .fields("name", "description", "alias")
                .analyzer("standard")));
    }

    public static Supplier<Query> createSupplierAliasMatchAutoSuggestion(String partialString) {
        return () -> Query.of(q -> q.match(m -> m
                .query(partialString)
                .field("alias")
                .analyzer("standard")));
    }
}
